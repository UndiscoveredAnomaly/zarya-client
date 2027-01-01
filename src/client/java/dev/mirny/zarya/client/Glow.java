package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.ZaryaMod;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class Glow {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int LEVELS = 5;

    private static final int FRAMEBUFFER = 36160;
    private static final int DEPTH_ATTACHMENT = 36096;
    private static final int TEXTURE_2D = 3553;
    private static final int FRAMEBUFFER_COMPLETE = 36053;

    private static final GlowEmitters EMITTERS = new GlowEmitters();
    private static final GlowEmitters LATE = new GlowEmitters();
    private static final float[] MATRIX = new float[16];
    private static final RenderTarget[] MIPS = new RenderTarget[LEVELS];

    private static RenderTarget emitterTarget;
    private static ShaderInstance sourceShader;
    private static ShaderInstance downShader;
    private static ShaderInstance upShader;
    private static ShaderInstance compositeShader;
    private static boolean broken;
    private static boolean depthWarned;
    private static boolean depthAttached;

    private Glow() {
    }

    public static void submit(Matrix4f pose, float[] quads, int argb) {
        if (broken) return;
        pose.get(MATRIX);
        EMITTERS.addQuads(MATRIX, quads, argb);
    }

    public static void submit(Matrix4f pose, float[] xyz, int[] argb, int count) {
        if (broken) return;
        pose.get(MATRIX);
        EMITTERS.addVertices(MATRIX, xyz, argb, count);
    }

    public static void submitLate(Matrix4f pose, float[] xyz, int[] argb, int count) {
        if (broken) return;
        pose.get(MATRIX);
        LATE.addVertices(MATRIX, xyz, argb, count);
    }

    static void beginFrame() {
        EMITTERS.clear();
        LATE.clear();
    }

    static void reset() {
        closeShaders();
        broken = false;
        depthWarned = false;
        EMITTERS.clear();
        LATE.clear();
    }

    static void run(Matrix4f modelView, Matrix4f projection) {
        run(EMITTERS, modelView, projection);
    }

    static void runLate(Matrix4f modelView, Matrix4f projection) {
        run(LATE, modelView, projection);
    }

    private static void run(GlowEmitters emitters, Matrix4f modelView, Matrix4f projection) {
        try {
            if (emitters.isEmpty() || broken || !loadShaders()) return;
            draw(emitters, modelView, projection);
        } catch (RuntimeException e) {
            broken = true;
            LOGGER.error("The glow pass failed; the glow is off until the resources reload", e);
        } finally {
            emitters.clear();
        }
    }

    private static void draw(GlowEmitters emitters, Matrix4f modelView, Matrix4f projection) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int width = main.width;
        int height = main.height;
        if (width <= 0 || height <= 0) return;

        int previousFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting previousSorting = RenderSystem.getVertexSorting();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        boolean pushed = false;
        try {
            ensureTargets(width, height);

            boolean pack = ShaderPacks.inUse();
            boolean test = GlowSettings.depthTest();
            GlStateManager._glBindFramebuffer(FRAMEBUFFER, emitterTarget.frameBufferId);
            if (pack) {
                if (depthAttached) {
                    GlStateManager._glFramebufferTexture2D(FRAMEBUFFER, DEPTH_ATTACHMENT, TEXTURE_2D, 0, 0);
                    depthAttached = false;
                }
            } else {
                GlStateManager._glFramebufferTexture2D(FRAMEBUFFER, DEPTH_ATTACHMENT, TEXTURE_2D, main.getDepthTextureId(), 0);
                depthAttached = true;
                if (GlStateManager.glCheckFramebufferStatus(FRAMEBUFFER) != FRAMEBUFFER_COMPLETE) {
                    if (!depthWarned) {
                        depthWarned = true;
                        LOGGER.warn("The main depth texture cannot be attached to the glow target; no glow this frame");
                    }
                    return;
                }
            }
            RenderSystem.viewport(0, 0, width, height);
            RenderSystem.clearColor(0F, 0F, 0F, 0F);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            if (pack) {
                RenderSystem.disableDepthTest();
            } else {
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(test ? GL11.GL_LEQUAL : GL11.GL_ALWAYS);
            }
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(1, main.getDepthTextureId());
            set(sourceShader, "DepthTest", pack && test ? 1F : 0F);
            set(sourceShader, "Margin", GlowSettings.margin());
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            stack.pushMatrix();
            pushed = true;
            stack.mul(modelView);
            RenderSystem.applyModelViewMatrix();
            BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int i = 0; i < emitters.vertexCount(); i++) {
                builder.addVertex(emitters.x(i), emitters.y(i), emitters.z(i)).setColor(emitters.argb(i));
            }
            MeshData mesh = builder.build();
            if (mesh != null) {
                RenderSystem.setShader(() -> sourceShader);
                BufferUploader.drawWithShader(mesh);
            }
            stack.popMatrix();
            pushed = false;
            RenderSystem.applyModelViewMatrix();

            RenderSystem.disableDepthTest();
            float radius = GlowSettings.radius();
            RenderTarget from = emitterTarget;
            for (int level = 0; level < LEVELS; level++) {
                pass(downShader, from, MIPS[level], radius, false);
                from = MIPS[level];
            }
            for (int level = LEVELS - 1; level > 0; level--) pass(upShader, MIPS[level], MIPS[level - 1], radius, true);

            main.bindWrite(true);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderTexture(0, MIPS[0].getColorTextureId());
            set(compositeShader, "Gain", GlowSettings.gain());
            RenderSystem.setShader(() -> compositeShader);
            fullscreen();
        } finally {
            if (pushed) {
                stack.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
            RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
            GlStateManager._glBindFramebuffer(FRAMEBUFFER, previousFramebuffer);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();
        }
    }

    private static void pass(ShaderInstance shader, RenderTarget source, RenderTarget target, float radius, boolean add) {
        target.bindWrite(true);
        if (add) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.disableBlend();
        }
        RenderSystem.setShaderTexture(0, source.getColorTextureId());
        set(shader, "TexelSize", 1F / source.width, 1F / source.height);
        set(shader, "Radius", radius);
        RenderSystem.setShader(() -> shader);
        fullscreen();
    }

    static void fullscreen() {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1F, -1F, 0F).setUv(0F, 0F);
        builder.addVertex(1F, -1F, 0F).setUv(1F, 0F);
        builder.addVertex(1F, 1F, 0F).setUv(1F, 1F);
        builder.addVertex(-1F, 1F, 0F).setUv(0F, 1F);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    static void set(ShaderInstance shader, String name, float x) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) uniform.set(x);
    }

    static void set(ShaderInstance shader, String name, float x, float y, float z, float w) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) uniform.set(x, y, z, w);
    }

    static void set(ShaderInstance shader, String name, float x, float y, float z) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) uniform.set(x, y, z);
    }

    static void set(ShaderInstance shader, String name, float x, float y) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) uniform.set(x, y);
    }

    private static void ensureTargets(int width, int height) {
        emitterTarget = target(emitterTarget, width, height);
        for (int level = 0; level < LEVELS; level++) {
            MIPS[level] = target(MIPS[level], Math.max(1, width >> (level + 1)), Math.max(1, height >> (level + 1)));
        }
    }

    private static RenderTarget target(RenderTarget existing, int width, int height) {
        RenderTarget t = existing;
        if (t == null) {
            t = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        } else if (t.width != width || t.height != height) {
            t.resize(width, height, Minecraft.ON_OSX);
        } else {
            return t;
        }
        GlStateManager._bindTexture(t.getColorTextureId());
        GlStateManager._texImage2D(TEXTURE_2D, 0, GL11.GL_RGB10_A2, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, null);
        GlStateManager._bindTexture(0);
        t.setClearColor(0F, 0F, 0F, 0F);
        t.setFilterMode(GL11.GL_LINEAR);
        return t;
    }

    private static boolean loadShaders() {
        if (sourceShader != null) return true;
        try {
            ResourceProvider provider = Minecraft.getInstance().getResourceManager();
            sourceShader = shader(provider, "glow_source", DefaultVertexFormat.POSITION_COLOR);
            downShader = shader(provider, "glow_down", DefaultVertexFormat.POSITION_TEX);
            upShader = shader(provider, "glow_up", DefaultVertexFormat.POSITION_TEX);
            compositeShader = shader(provider, "glow_composite", DefaultVertexFormat.POSITION_TEX);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot load the glow shaders; the glow is off until the resources reload", e);
            closeShaders();
            broken = true;
            return false;
        }
    }

    static ShaderInstance shader(ResourceProvider provider, String name, VertexFormat format) throws IOException {
        return new ShaderInstance(provider, ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, name), format);
    }

    private static void closeShaders() {
        for (ShaderInstance shader : new ShaderInstance[]{sourceShader, downShader, upShader, compositeShader}) {
            if (shader != null) shader.close();
        }
        sourceShader = null;
        downShader = null;
        upShader = null;
        compositeShader = null;
    }
}
