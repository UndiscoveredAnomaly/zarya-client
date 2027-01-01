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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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

public final class CoreVolume {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_TEXELS = 1 << 20;

    private record Entry(BlockPos pos, double x, double y, double z, float level, float radius, float[] rgb,
                         float diskShape, float diskInner, float diskOuter) {
    }

    private record Bake(int grid, int radius, int version, int rays, float softness, byte[] data) {
    }

    private static final ExecutorService BAKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "zarya-core-volume");
        thread.setDaemon(true);
        return thread;
    });

    private static final float PROBE_PATHS = 2F;

    private static Entry entry;
    private static Entry shown;
    private static ShaderInstance shader;
    private static ShaderInstance compositeShader;
    private static ShaderInstance upsampleShader;
    private static RenderTarget target;
    private static RenderTarget probeTarget;
    private static int fieldTexture = -1;
    private static int fieldGrid = -1;
    private static int bakedVersion = -1;
    private static int bakedRays = -1;
    private static float bakedSoftness = -1F;
    private static Future<Bake> baking;
    private static boolean broken;

    private CoreVolume() {
    }

    public static void submit(BlockPos pos, float lit, float ballRadius, float[] rgb, float unrest, float disk,
                              float diskShape, float diskInner, float diskOuter) {
        if (broken || CoreLightSettings.volume() == CoreLightSettings.Volume.OFF || lit <= 0.001F) return;
        float amount = CoreLightSettings.volumeAmount(unrest, disk, lit);
        if (amount <= 0.001F) return;
        if (entry != null && entry.level >= amount) return;
        entry = new Entry(pos.immutable(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, amount, ballRadius,
                new float[]{rgb[0], rgb[1], rgb[2]}, diskShape, diskInner, diskOuter);
    }

    static void beginFrame() {
        entry = null;
        shown = null;
    }

    static void reset() {
        close();
        if (baking != null) {
            baking.cancel(true);
            baking = null;
        }
        if (fieldTexture != -1) {
            GlStateManager._deleteTexture(fieldTexture);
            fieldTexture = -1;
        }
        fieldGrid = -1;
        bakedVersion = -1;
        bakedRays = -1;
        bakedSoftness = -1F;
        if (target != null) {
            target.destroyBuffers();
            target = null;
        }
        if (probeTarget != null) {
            probeTarget.destroyBuffers();
            probeTarget = null;
        }
        broken = false;
    }

    static void run(Matrix4f modelView, Matrix4f projection) {
        Entry e = entry;
        try {
            if (e == null || broken || !load()) return;
            Minecraft minecraft = Minecraft.getInstance();
            Level level = minecraft.level;
            RenderTarget main = minecraft.getMainRenderTarget();
            if (level == null || main.width <= 0 || main.height <= 0) return;
            int radius = CoreLightMath.radius(CoreLightSettings.range());
            CoreOcclusion.Grid grid = CoreOcclusion.grid(level, e.pos, radius);
            bake(grid, e.radius);
            if (fieldTexture == -1 || fieldGrid != grid.grid) return;
            draw(minecraft, minecraft.gameRenderer.getMainCamera().getPosition(), main, e, grid, modelView, IrisMatrices.projection(projection));
            shown = e;
        } catch (RuntimeException ex) {
            broken = true;
            LOGGER.error("The core haze pass failed; the core's haze is off until the resources reload", ex);
        } finally {
            entry = null;
        }
    }

    private static void bake(CoreOcclusion.Grid grid, float ballRadius) {
        if (baking != null) {
            if (!baking.isDone()) return;
            try {
                Bake result = baking.get();
                baking = null;
                if (result.grid == grid.grid) {
                    upload(result);
                    bakedVersion = result.version;
                    bakedRays = result.rays;
                    bakedSoftness = result.softness;
                }
            } catch (Exception ex) {
                baking = null;
                LOGGER.error("The core haze bake failed; it will be tried again", ex);
            }
        }
        int rays = CoreLightSettings.rays();
        float softness = CoreLightSettings.softness();
        if ((bakedVersion == grid.version && bakedRays == rays && bakedSoftness == softness) || baking != null) return;
        boolean[] snapshot = grid.solid.clone();
        int g = grid.grid;
        int r = grid.radius;
        int version = grid.version;
        int threads = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() / 2));
        baking = BAKER.submit(() -> new Bake(g, r, version, rays, softness,
                CoreLightMath.visibilityField(snapshot, g, r, ballRadius, rays, softness, threads)));
    }

    private static void upload(Bake bake) {
        if (fieldTexture == -1 || fieldGrid != bake.grid) {
            if (fieldTexture == -1) fieldTexture = GlStateManager._genTexture();
            fieldGrid = bake.grid;
        }
        ByteBuffer buffer = BufferUtils.createByteBuffer(bake.data.length);
        buffer.put(bake.data).flip();
        int previous = GlStateManager._getActiveTexture();
        GlStateManager._activeTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, fieldTexture);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL12.GL_TEXTURE_WRAP_R, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL12.glTexImage3D(GL12.GL_TEXTURE_3D, 0, GL30.GL_R8, bake.grid, bake.grid, bake.grid, 0, GL11.GL_RED,
                GL11.GL_UNSIGNED_BYTE, buffer);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
        GlStateManager._activeTexture(previous);
    }

    static void haze(RenderTarget onto, Vec3 eye, Matrix4f view, Matrix4f projection) {
        Minecraft minecraft = Minecraft.getInstance();
        Entry e = shown;
        if (e == null || broken || minecraft.level == null) return;
        CoreOcclusion.Grid grid = CoreOcclusion.grid(minecraft.level, e.pos, CoreLightMath.radius(CoreLightSettings.range()));
        if (fieldTexture == -1 || fieldGrid != grid.grid) return;
        Entry there = new Entry(e.pos, e.x, e.y, e.z, e.level * PROBE_PATHS, e.radius, e.rgb, e.diskShape, e.diskInner, e.diskOuter);
        RenderTarget screen = target;
        target = probeTarget;
        try {
            draw(minecraft, eye, onto, there, grid, view, projection);
        } finally {
            probeTarget = target;
            target = screen;
        }
    }

    private static void draw(Minecraft minecraft, Vec3 camera, RenderTarget main, Entry e, CoreOcclusion.Grid grid, Matrix4f modelView,
                             Matrix4f projection) {
        int width = main.width;
        int height = main.height;
        int scale = Math.max(1, Math.min(4, (int) Math.ceil(Math.sqrt((double) (width * height) / MAX_TEXELS))));
        int smallWidth = Math.max(1, width / (2 * scale));
        int smallHeight = Math.max(1, height / (2 * scale));

        int previousFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        try {
            if (target == null) {
                target = new TextureTarget(smallWidth, smallHeight, false, Minecraft.ON_OSX);
                target.setFilterMode(GL11.GL_LINEAR);
            } else if (target.width != smallWidth || target.height != smallHeight) {
                target.resize(smallWidth, smallHeight, Minecraft.ON_OSX);
            }
            target.setClearColor(0F, 0F, 0F, 0F);
            target.bindWrite(true);
            RenderSystem.viewport(0, 0, smallWidth, smallHeight);
            RenderSystem.clearColor(0F, 0F, 0F, 0F);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

            GlStateManager._activeTexture(GL13.GL_TEXTURE0 + 2);
            GL11.glBindTexture(GL12.GL_TEXTURE_3D, fieldTexture);
            RenderSystem.setShaderTexture(0, main.getColorTextureId());
            RenderSystem.setShaderTexture(1, main.getDepthTextureId());

            Glow.set(shader, "Proj", projection.m00(), projection.m11(), projection.m20(), projection.m21());
            Glow.set(shader, "Proj2", projection.m22(), projection.m32());
            Glow.set(shader, "Right", modelView.m00(), modelView.m10(), modelView.m20());
            Glow.set(shader, "Up", modelView.m01(), modelView.m11(), modelView.m21());
            Glow.set(shader, "Back", modelView.m02(), modelView.m12(), modelView.m22());
            Glow.set(shader, "CorePos", (float) (e.x - camera.x), (float) (e.y - camera.y), (float) (e.z - camera.z));
            Glow.set(shader, "CoreRgb", e.rgb[0], e.rgb[1], e.rgb[2]);
            Glow.set(shader, "GridOrigin", (float) (e.x - grid.radius - camera.x), (float) (e.y - grid.radius - camera.y),
                    (float) (e.z - grid.radius - camera.z));
            Glow.set(shader, "GridSize", grid.grid);
            Glow.set(shader, "CoreRange", CoreLightSettings.range());
            Glow.set(shader, "BallRadius", e.radius);
            Glow.set(shader, "DiskShape", e.diskShape);
            Glow.set(shader, "DiskInner", e.diskInner);
            Glow.set(shader, "DiskOuter", e.diskOuter);
            Glow.set(shader, "Level", e.level);
            Glow.set(shader, "Density", CoreLightSettings.volumeGain());
            Glow.set(shader, "FalloffExp", CoreLightSettings.falloff());
            Glow.set(shader, "FalloffScale", (float) CoreLightMath.falloffScale(CoreLightSettings.falloff()));
            Glow.set(shader, "FadeStart", CoreLightSettings.reach());
            Glow.set(shader, "ClearWidth", CoreLightSettings.clear());
            Glow.set(shader, "Peak", CoreLightSettings.volumePeak());
            Glow.set(shader, "DiskGain", CoreLightSettings.diskGain());
            Glow.set(shader, "AirShare", CoreLightSettings.airShare());
            Glow.set(shader, "Steps", CoreLightSettings.steps());
            float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
            Glow.set(shader, "Time", (float) (AnimClock.seconds(minecraft.level.getGameTime(), partialTick) % 1000.0));
            Glow.set(shader, "Debug", CoreLightSettings.debug());
            RenderSystem.setShader(() -> shader);
            Glow.fullscreen();

            GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);

            main.bindWrite(true);
            RenderSystem.viewport(0, 0, width, height);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderTexture(0, target.getColorTextureId());
            if (CoreLightSettings.upsample()) {
                RenderSystem.setShaderTexture(1, main.getDepthTextureId());
                Glow.set(upsampleShader, "Proj2", projection.m22(), projection.m32());
                RenderSystem.setShader(() -> upsampleShader);
            } else {
                Glow.set(compositeShader, "Gain", 1F);
                RenderSystem.setShader(() -> compositeShader);
            }
            Glow.fullscreen();
        } finally {
            GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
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

    static String status() {
        return String.format(Locale.ROOT, "Core haze: %s, gain %.2f, haze %.2f, %d steps, falloff exponent %.2f, reach %.2f, clear %.1f, peak %.2f, after the collapse: disk %.2f, air %.2f, %d rays from a %.1f-block source, depth-aware upsample %s, baked %d of grid %d",
                CoreLightSettings.volume().name().toLowerCase(Locale.ROOT), CoreLightSettings.volumeGain(), CoreLightSettings.haze(),
                CoreLightSettings.steps(), CoreLightSettings.falloff(), CoreLightSettings.reach(), CoreLightSettings.clear(), CoreLightSettings.volumePeak(), CoreLightSettings.diskGain(),
                CoreLightSettings.airShare(), CoreLightSettings.rays(), CoreLightSettings.softness(),
                CoreLightSettings.upsample() ? "on" : "off", bakedVersion, fieldGrid);
    }

    private static boolean load() {
        try {
            var provider = Minecraft.getInstance().getResourceManager();
            if (shader == null) shader = Glow.shader(provider, "core_volume", DefaultVertexFormat.POSITION_TEX);
            if (compositeShader == null) compositeShader = Glow.shader(provider, "glow_composite", DefaultVertexFormat.POSITION_TEX);
            if (upsampleShader == null) upsampleShader = Glow.shader(provider, "core_volume_composite", DefaultVertexFormat.POSITION_TEX);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot load the core haze shaders; the core's haze is off until the resources reload", e);
            close();
            broken = true;
            return false;
        }
    }

    private static void close() {
        if (shader != null) shader.close();
        if (compositeShader != null) compositeShader.close();
        if (upsampleShader != null) upsampleShader.close();
        shader = null;
        compositeShader = null;
        upsampleShader = null;
    }
}
