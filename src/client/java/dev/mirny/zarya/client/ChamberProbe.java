package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class ChamberProbe {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long BUILD_NANOS = 2_500_000L;
    private static final long FORGET_NANOS = 5_000_000_000L;
    private static final double FADE_NANOS = 5e8;
    private static final int HURRY_FRAMES = 2;
    private static final int REFRESH_FRAMES = 10;

    private static final class ProbeCamera extends Camera {
        void place(Vec3 at) {
            setPosition(at);
        }
    }

    private static final FrameGuard GUARD = new FrameGuard();
    private static final ProbeCamera CAMERA = new ProbeCamera();
    private static final Matrix4f PROJECTION = new Matrix4f(
            1F / ProbeMath.TAN, 0, 0, 0,
            0, 1F / ProbeMath.TAN, 0, 0,
            0, 0, ProbeMath.depthScale(), -1,
            0, 0, ProbeMath.depthOffset(), 0);

    private static BlockPos wanted;
    private static boolean wantedCollapsed;
    private static long wantedAt;
    private static BlockPos pos;
    private static Level level;
    private static ChamberMesh mesh;
    private static RenderTarget faceTarget;
    private static RenderTarget atlas;
    private static boolean collapsed;
    private static int face;
    private static int drawn;
    private static int hurry;
    private static int wait;
    private static long readyAt;
    private static boolean tooSlow;
    private static boolean broken;

    private ChamberProbe() {
    }

    static void submit(BlockPos core, boolean afterCollapse) {
        wanted = core.immutable();
        wantedCollapsed = afterCollapse;
    }

    static float strength() {
        if (atlas == null || drawn < ProbeMath.FACES) return 0F;
        return (float) Math.min(1, (System.nanoTime() - readyAt) / FADE_NANOS);
    }

    static RenderTarget atlas() {
        return atlas;
    }

    static void reset() {
        release();
        broken = false;
        tooSlow = false;
    }

    static void run() {
        BlockPos core = wanted;
        wanted = null;
        Minecraft minecraft = Minecraft.getInstance();
        long now = System.nanoTime();
        if (core == null || minecraft.level == null) {
            if (now - wantedAt > FORGET_NANOS || minecraft.level != level) {
                release();
                tooSlow = false;
            }
            return;
        }
        wantedAt = now;
        if (level != null && (level != minecraft.level || !core.equals(pos))) {
            release();
            tooSlow = false;
        }
        if (broken || tooSlow) return;
        try {
            step(minecraft, core, now);
        } catch (RuntimeException e) {
            broken = true;
            release();
            LOGGER.error("The chamber capture failed; the lens goes without it until the resources reload", e);
        }
    }

    private static void step(Minecraft minecraft, BlockPos core, long now) {
        if (mesh == null) {
            if (!loaded(minecraft.level, core)) return;
            level = minecraft.level;
            pos = core;
            mesh = new ChamberMesh(level, core);
            collapsed = wantedCollapsed;
            hurry = ProbeMath.FACES;
        }
        if (!mesh.done()) {
            mesh.work(BUILD_NANOS);
            return;
        }

        if (!minecraft.isWindowActive()) {
            GUARD.reset();
        } else if (GUARD.frame(now, FrameGuard.floor(minecraft.options.framerateLimit().get()))) {
            LOGGER.info("Under {} FPS for {} seconds: the lens goes without the chamber capture until the next collapse", (int) FrameGuard.FPS, FrameGuard.SECONDS);
            release();
            level = minecraft.level;
            pos = core;
            tooSlow = true;
            return;
        }
        if (wantedCollapsed != collapsed) {
            collapsed = wantedCollapsed;
            hurry = ProbeMath.FACES;
        }
        if (hurry == 0 && !Lens.drawn()) return;
        if (++wait < (hurry > 0 ? HURRY_FRAMES : REFRESH_FRAMES)) return;
        wait = 0;
        capture(minecraft, face);
        face = (face + 1) % ProbeMath.FACES;
        if (hurry > 0) hurry--;
        if (drawn < ProbeMath.FACES && ++drawn == ProbeMath.FACES) readyAt = System.nanoTime();
    }

    private static boolean loaded(Level level, BlockPos core) {
        for (int x = -ChamberMesh.RADIUS; x <= ChamberMesh.RADIUS; x += 16) {
            for (int z = -ChamberMesh.RADIUS; z <= ChamberMesh.RADIUS; z += 16) {
                if (!level.hasChunk(SectionPos.blockToSectionCoord(core.getX() + x), SectionPos.blockToSectionCoord(core.getZ() + z))) return false;
            }
        }
        return true;
    }

    private static Matrix4f view(int index) {
        float[] r = ProbeMath.right(index);
        float[] u = ProbeMath.up(index);
        float[] f = ProbeMath.forward(index);
        return new Matrix4f(
                r[0], u[0], -f[0], 0,
                r[1], u[1], -f[1], 0,
                r[2], u[2], -f[2], 0,
                0, 0, 0, 1);
    }

    private static void capture(Minecraft minecraft, int index) {
        int size = ProbeMath.SIZE;
        int previousDraw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int previousRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting previousSorting = RenderSystem.getVertexSorting();
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        FogShape fogShape = RenderSystem.getShaderFogShape();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        Matrix4f view = view(index);
        Vec3 eye = Vec3.atCenterOf(pos);
        stack.pushMatrix();
        try {
            if (faceTarget == null) faceTarget = new TextureTarget(size, size, true, Minecraft.ON_OSX);
            if (atlas == null) {
                atlas = new TextureTarget(size * ProbeMath.COLUMNS, size * ProbeMath.ROWS, true, Minecraft.ON_OSX);
                atlas.setFilterMode(GL11.GL_LINEAR);
            }
            faceTarget.bindWrite(true);
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.clearColor(0F, 0F, 0F, 0F);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.setProjectionMatrix(PROJECTION, VertexSorting.DISTANCE_TO_ORIGIN);
            stack.identity().mul(view);
            RenderSystem.applyModelViewMatrix();
            FogRenderer.setupNoFog();

            Runnable bind = () -> faceTarget.bindWrite(true);
            mesh.drawSolid(view, PROJECTION, bind);
            machines(minecraft, view, eye);
            bind.run();
            mesh.drawClear(view, PROJECTION, bind);

            CoreLights.light(faceTarget, eye, view, PROJECTION);
            CoreVolume.haze(faceTarget, eye, view, PROJECTION);

            int x = index % ProbeMath.COLUMNS * size;
            int y = index / ProbeMath.COLUMNS * size;
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, faceTarget.frameBufferId);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, atlas.frameBufferId);
            GL30.glBlitFramebuffer(0, 0, size, size, x, y, x + size, y + size, GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
            RenderSystem.setShaderFogShape(fogShape);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, previousDraw);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();
        }
    }

    private static void machines(Minecraft minecraft, Matrix4f view, Vec3 eye) {
        BlockEntityRenderDispatcher dispatcher = minecraft.getBlockEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        Frustum frustum = new Frustum(view, PROJECTION);
        frustum.prepare(eye.x, eye.y, eye.z);
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        PoseStack pose = new PoseStack();
        Frustum previous = ViewCull.current();
        CAMERA.place(eye);
        try {
            ViewCull.frame(frustum);
            dispatcher.prepare(level, CAMERA, minecraft.hitResult);
            for (BlockEntity machine : mesh.machines()) {
                if (machine.isRemoved() || !ClientHooks.isBlockEntityRendererVisible(dispatcher, machine, frustum)) continue;
                BlockPos at = machine.getBlockPos();
                pose.pushPose();
                pose.translate(at.getX() - eye.x, at.getY() - eye.y, at.getZ() - eye.z);
                dispatcher.render(machine, partialTick, pose, buffers);
                pose.popPose();
            }
            faceTarget.bindWrite(true);
            buffers.endBatch();
        } finally {
            ViewCull.frame(previous);
            dispatcher.prepare(level, minecraft.gameRenderer.getMainCamera(), minecraft.hitResult);
        }
    }

    private static void release() {
        if (mesh != null) mesh.close();
        if (faceTarget != null) faceTarget.destroyBuffers();
        if (atlas != null) atlas.destroyBuffers();
        mesh = null;
        faceTarget = null;
        atlas = null;
        level = null;
        pos = null;
        face = 0;
        drawn = 0;
        wait = 0;
        GUARD.reset();
    }
}
