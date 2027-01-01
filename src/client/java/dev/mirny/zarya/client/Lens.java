package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class Lens {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean pending;
    private static boolean drawn;
    private static final Vector3f CENTER = new Vector3f();
    private static float horizonRadius;
    private static float strength;
    private static float diskOuter;
    private static float diskLevel;
    private static double time;

    private static RenderTarget halfTarget;
    private static RenderTarget fullTarget;
    private static ShaderInstance marchShader;
    private static ShaderInstance kerrShader;
    private static ShaderInstance compositeShader;
    private static boolean broken;
    private static boolean kerrBroken;

    private Lens() {
    }

    static boolean available() {
        return !broken && CoreSettings.lens() > 0.001F;
    }

    static void submit(Matrix4f pose, double x, double y, double z, float horizon, float lensStrength, float outerRadius, float level, double seconds) {
        if (broken || !(lensStrength > 0.001F) || pending && lensStrength < strength) return;
        pose.transformPosition((float) x, (float) y, (float) z, CENTER);
        horizonRadius = horizon;
        strength = lensStrength;
        diskOuter = outerRadius;
        diskLevel = level;
        time = seconds;
        pending = true;
    }

    static boolean drawn() {
        return drawn;
    }

    static void beginFrame() {
        pending = false;
        drawn = false;
        strength = 0F;
    }

    static void reset() {
        close();
        broken = false;
        kerrBroken = false;
        pending = false;
    }

    static void run(Matrix4f modelView, Matrix4f projection) {
        if (!pending || broken) return;
        try {
            if (!load()) return;
            draw(modelView, projection);
        } catch (RuntimeException e) {
            broken = true;
            LOGGER.error("The lens pass failed; the lens is off until the resources reload", e);
        } finally {
            pending = false;
        }
    }

    private static void draw(Matrix4f modelView, Matrix4f projection) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int width = main.width;
        int height = main.height;
        if (width <= 0 || height <= 0) return;
        double[] right = {modelView.m00(), modelView.m10(), modelView.m20()};
        double[] up = {modelView.m01(), modelView.m11(), modelView.m21()};
        double[] back = {modelView.m02(), modelView.m12(), modelView.m22()};
        LensMath.Params p = LensMath.params(CENTER.x, CENTER.y, CENTER.z, horizonRadius, strength * Math.min(1F, CoreSettings.lens()), CoreSettings.spin(), diskOuter, diskLevel,
                right, up, back, projection.m00(), projection.m11(), projection.m22(), projection.m32());
        if (p == null) return;
        drawn = true;

        int smallWidth = Math.max(1, Math.round(width * CoreSettings.lensScale()));
        int smallHeight = Math.max(1, Math.round(height * CoreSettings.lensScale()));
        int previousFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        try {
            halfTarget = target(halfTarget, smallWidth, smallHeight, GL11.GL_LINEAR);
            fullTarget = target(fullTarget, width, height, GL11.GL_NEAREST);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            main.setFilterMode(GL11.GL_LINEAR);

            halfTarget.bindWrite(true);
            RenderSystem.clearColor(0F, 0F, 0F, 0F);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.setShaderTexture(0, main.getColorTextureId());
            RenderSystem.setShaderTexture(1, main.getDepthTextureId());
            float probe = ChamberProbe.strength();
            RenderTarget chamber = probe > 0F ? ChamberProbe.atlas() : main;
            RenderSystem.setShaderTexture(2, chamber.getColorTextureId());
            RenderSystem.setShaderTexture(3, chamber.getDepthTextureId());
            ShaderInstance march = spinning() ? kerrShader : marchShader;
            camera(march, p);
            Glow.set(march, "HorizonBlocks", p.horizonBlocks);
            Glow.set(march, "Box", p.boxX0, p.boxY0, p.boxX1, p.boxY1);
            Glow.set(march, "FadeW", p.fade);
            CoreDisk.Layer a = CoreDisk.layer(time, 0);
            CoreDisk.Layer b = CoreDisk.layer(time, 1);
            Glow.set(march, "Layers", (float) a.age(), (float) a.weight(), (float) b.age(), (float) b.weight());
            Glow.set(march, "Seeds", a.seed(), b.seed());
            Glow.set(march, "Shutter", (float) (CoreSettings.diskSpeed() * CoreDisk.FRAME));

            Glow.set(march, "Time", (float) (time / CoreSettings.DEFAULT_DISK_SPEED % 1000.0));
            Glow.set(march, "Steps", CoreSettings.lensSteps());
            Glow.set(march, "Probe", probe, ProbeMath.TAN, ProbeMath.depthScale(), ProbeMath.depthOffset());
            if (spinning()) Glow.set(march, "Spin", p.spin);
            else Glow.set(march, "DPhi", 0.05F);
            Glow.set(march, "Inner", p.inner);
            Glow.set(march, "Outer", p.outer);
            Glow.set(march, "Level", p.level);
            Glow.set(march, "Gain", LensMath.DISK_GAIN * CoreSettings.disk());
            RenderSystem.setShader(() -> march);
            box(p.boxX0, p.boxY0, p.boxX1, p.boxY1);

            fullTarget.bindWrite(true);
            RenderSystem.setShaderTexture(0, main.getColorTextureId());
            RenderSystem.setShaderTexture(2, halfTarget.getColorTextureId());
            Glow.set(compositeShader, "Strength", p.strength);
            RenderSystem.setShader(() -> compositeShader);
            Glow.fullscreen();
            main.setFilterMode(GL11.GL_NEAREST);

            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fullTarget.frameBufferId);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
            GL30.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        } finally {
            main.setFilterMode(GL11.GL_NEAREST);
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

    private static void camera(ShaderInstance shader, LensMath.Params p) {
        Glow.set(shader, "CamPos", p.camX, p.camY, p.camZ);
        Glow.set(shader, "Right", p.rightX, p.rightY, p.rightZ);
        Glow.set(shader, "Up", p.upX, p.upY, p.upZ);
        Glow.set(shader, "Fwd", p.fwdX, p.fwdY, p.fwdZ);
        Glow.set(shader, "TanHalf", p.tanX, p.tanY);
        Glow.set(shader, "ProjZ", p.projM22, p.projM32);
        Glow.set(shader, "FrontZ", p.frontZ);
        Glow.set(shader, "Band", p.band);
    }

    private static void box(float x0, float y0, float x1, float y1) {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(x0, y0, 0F).setUv(x0 * 0.5F + 0.5F, y0 * 0.5F + 0.5F);
        builder.addVertex(x1, y0, 0F).setUv(x1 * 0.5F + 0.5F, y0 * 0.5F + 0.5F);
        builder.addVertex(x1, y1, 0F).setUv(x1 * 0.5F + 0.5F, y1 * 0.5F + 0.5F);
        builder.addVertex(x0, y1, 0F).setUv(x0 * 0.5F + 0.5F, y1 * 0.5F + 0.5F);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    private static RenderTarget target(RenderTarget existing, int width, int height, int filter) {
        RenderTarget t = existing;
        if (t == null) {
            t = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        } else if (t.width != width || t.height != height) {
            t.resize(width, height, Minecraft.ON_OSX);
        } else {
            return t;
        }
        t.setClearColor(0F, 0F, 0F, 0F);
        t.setFilterMode(filter);
        return t;
    }

    private static boolean spinning() {
        return CoreSettings.spin() > 0.0005F && !kerrBroken && kerrShader != null;
    }

    private static boolean load() {
        try {
            var provider = Minecraft.getInstance().getResourceManager();
            if (marchShader == null) marchShader = Glow.shader(provider, "lens_march", DefaultVertexFormat.POSITION_TEX);
            if (compositeShader == null) compositeShader = Glow.shader(provider, "lens_composite", DefaultVertexFormat.POSITION_TEX);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot load the lens shaders; the lens is off until the resources reload", e);
            close();
            broken = true;
            return false;
        }
        if (CoreSettings.spin() > 0.0005F && !kerrBroken && kerrShader == null) {
            try {
                kerrShader = Glow.shader(Minecraft.getInstance().getResourceManager(), "lens_march_kerr", DefaultVertexFormat.POSITION_TEX);
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Cannot load the spinning-hole lens shader; the lens uses the non-rotating one until the resources reload", e);
                kerrBroken = true;
            }
        }
        return true;
    }

    private static void close() {
        if (marchShader != null) marchShader.close();
        if (kerrShader != null) kerrShader.close();
        if (compositeShader != null) compositeShader.close();
        marchShader = null;
        kerrShader = null;
        compositeShader = null;
    }
}
