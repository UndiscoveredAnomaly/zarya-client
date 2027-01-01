package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class CoreLights {
    private static final Logger LOGGER = LogUtils.getLogger();

    private record Entry(BlockPos pos, double x, double y, double z, float level, float radius, float[] rgb,
                         float diskShape, float diskInner, float diskOuter) {
    }

    private static Entry entry;
    private static Entry shown;
    private static ShaderInstance shader;
    private static RenderTarget scene;
    private static RenderTarget probeScene;
    private static int texture = -1;
    private static int textureRadius = -1;
    private static int textureVersion = -1;
    private static boolean broken;

    private CoreLights() {
    }

    public static void submit(BlockPos pos, float level, float ballRadius, float[] rgb,
                              float diskShape, float diskInner, float diskOuter) {
        if (broken || level <= 0.001F || !CoreLightSettings.enabled()) return;
        if (entry != null && entry.level >= level) return;
        entry = new Entry(pos.immutable(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, level, ballRadius,
                new float[]{rgb[0], rgb[1], rgb[2]}, diskShape, diskInner, diskOuter);
    }

    static void beginFrame() {
        entry = null;
        shown = null;
    }

    static void reset() {
        close();
        if (texture != -1) {
            GlStateManager._deleteTexture(texture);
            texture = -1;
        }
        textureRadius = -1;
        textureVersion = -1;
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
        if (probeScene != null) {
            probeScene.destroyBuffers();
            probeScene = null;
        }
        broken = false;
    }

    static void run(Matrix4f modelView, Matrix4f projection) {
        Entry e = entry;
        try {
            if (e == null || broken || !CoreLightSettings.enabled() || !load()) return;
            Minecraft minecraft = Minecraft.getInstance();
            Level level = minecraft.level;
            RenderTarget main = minecraft.getMainRenderTarget();
            if (level == null || main.width <= 0 || main.height <= 0) return;
            int radius = CoreLightMath.radius(CoreLightSettings.range());
            CoreOcclusion.Grid grid = CoreOcclusion.grid(level, e.pos, radius);
            upload(grid);
            draw(minecraft.gameRenderer.getMainCamera().getPosition(), main, e, grid, modelView, IrisMatrices.projection(projection));
            shown = e;
        } catch (RuntimeException ex) {
            broken = true;
            LOGGER.error("The core light pass failed; the core's light is off until the resources reload", ex);
        } finally {
            entry = null;
        }
    }

    static void light(RenderTarget target, Vec3 eye, Matrix4f view, Matrix4f projection) {
        Level level = Minecraft.getInstance().level;
        if (shown == null || broken || level == null) return;
        CoreOcclusion.Grid grid = CoreOcclusion.grid(level, shown.pos, CoreLightMath.radius(CoreLightSettings.range()));
        RenderTarget screen = scene;
        scene = probeScene;
        try {
            draw(eye, target, shown, grid, view, projection);
        } finally {
            probeScene = scene;
            scene = screen;
        }
    }

    private static void draw(Vec3 camera, RenderTarget main, Entry e, CoreOcclusion.Grid grid, Matrix4f modelView,
                             Matrix4f projection) {
        int width = main.width;
        int height = main.height;

        int previousFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int previousRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        try {
            copyScene(main, width, height);
            main.bindWrite(true);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.setShaderTexture(0, scene.getColorTextureId());
            RenderSystem.setShaderTexture(1, main.getDepthTextureId());
            RenderSystem.setShaderTexture(2, texture);

            Glow.set(shader, "Proj", projection.m00(), projection.m11(), projection.m20(), projection.m21());
            Glow.set(shader, "Proj2", projection.m22(), projection.m32());
            Glow.set(shader, "Right", modelView.m00(), modelView.m10(), modelView.m20());
            Glow.set(shader, "Up", modelView.m01(), modelView.m11(), modelView.m21());
            Glow.set(shader, "Back", modelView.m02(), modelView.m12(), modelView.m22());
            Glow.set(shader, "CamFrac", (float) (camera.x - Math.floor(camera.x)), (float) (camera.y - Math.floor(camera.y)),
                    (float) (camera.z - Math.floor(camera.z)));
            Glow.set(shader, "CorePos", (float) (e.x - camera.x), (float) (e.y - camera.y), (float) (e.z - camera.z));
            Glow.set(shader, "CoreRgb", e.rgb[0], e.rgb[1], e.rgb[2]);
            Glow.set(shader, "CoreLevel", e.level);
            Glow.set(shader, "CoreRange", CoreLightSettings.range());
            Glow.set(shader, "BallRadius", e.radius);
            Glow.set(shader, "DiskShape", e.diskShape);
            Glow.set(shader, "DiskInner", e.diskInner);
            Glow.set(shader, "DiskOuter", e.diskOuter);
            Glow.set(shader, "GridOrigin", (float) (e.x - grid.radius - camera.x), (float) (e.y - grid.radius - camera.y),
                    (float) (e.z - grid.radius - camera.z));
            Glow.set(shader, "Grid", grid.grid);
            Glow.set(shader, "MaxSteps", Math.min(CoreLightMath.MAX_STEPS, grid.grid * 3));
            Glow.set(shader, "Gain", CoreLightSettings.gain());
            Glow.set(shader, "Floor", CoreLightSettings.floor());
            Glow.set(shader, "Peak", CoreLightSettings.peak());
            Glow.set(shader, "Debug", CoreLightSettings.debug());
            RenderSystem.setShader(() -> shader);
            Glow.fullscreen();
        } finally {
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, previousFramebuffer);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();
        }
    }

    private static void copyScene(RenderTarget main, int width, int height) {
        if (scene == null) {
            scene = new TextureTarget(width, height, false, Minecraft.ON_OSX);
            scene.setFilterMode(GL11.GL_NEAREST);
        } else if (scene.width != width || scene.height != height) {
            scene.resize(width, height, Minecraft.ON_OSX);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
        GL30.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
    }

    private static void upload(CoreOcclusion.Grid grid) {
        int g = grid.grid;
        boolean resize = texture == -1 || textureRadius != g;
        if (resize) {
            if (texture == -1) texture = GlStateManager._genTexture();
            textureRadius = g;
            textureVersion = -1;
        }
        if (!resize && textureVersion == grid.version) return;
        textureVersion = grid.version;

        byte[] data = CoreLightMath.pack(grid.solid, g);
        ByteBuffer buffer = BufferUtils.createByteBuffer(data.length);
        buffer.put(data).flip();

        int previous = GlStateManager._getActiveTexture();
        GlStateManager._activeTexture(GL13.GL_TEXTURE0 + 2);
        GlStateManager._bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_R8, g, g * g, 0, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE, buffer);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        GlStateManager._activeTexture(previous);
    }

    static String status() {
        return String.format(Locale.ROOT, "Core light: %s, gain %.2f, range %.1f blocks (grid %d), floor %.2f, peak %.2f, volume %s"
                        + " (gain %.2f, haze %.2f, %d steps), debug %d", CoreLightSettings.enabled() ? "on" : "off",
                CoreLightSettings.gain(), CoreLightSettings.range(), CoreLightMath.grid(CoreLightMath.radius(CoreLightSettings.range())),
                CoreLightSettings.floor(), CoreLightSettings.peak(), CoreLightSettings.volume().name().toLowerCase(Locale.ROOT),
                CoreLightSettings.volumeGain(), CoreLightSettings.haze(), CoreLightSettings.steps(), CoreLightSettings.debug());
    }

    private static boolean load() {
        if (shader != null) return true;
        try {
            shader = Glow.shader(Minecraft.getInstance().getResourceManager(), "core_light", DefaultVertexFormat.POSITION_TEX);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot load the core light shader; the core's light is off until the resources reload", e);
            close();
            broken = true;
            return false;
        }
    }

    private static void close() {
        if (shader != null) shader.close();
        shader = null;
    }
}
