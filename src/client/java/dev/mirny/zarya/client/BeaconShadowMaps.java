package dev.mirny.zarya.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.mixin.client.LevelRendererAccessor;
import dev.mirny.zarya.mixin.client.ViewAreaAccessor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

final class BeaconShadowMaps {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int SIZE = BeaconLightMath.SHADOW_SIZE;
    private static final int FACES = BeaconLightMath.SHADOW_FACES;
    private static final int LAYERS = BeaconLightMath.SHADOW_LAYERS;
    private static final float NEAR = BeaconLightMath.SHADOW_NEAR;
    private static final float FAR = BeaconLightMath.SHADOW_FAR;

    private static final float[] FORWARD = {
            1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1
    };
    private static final float[] UP = {
            0, -1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, -1, 0, 0, -1, 0
    };

    private static final Matrix4f[] VIEW = new Matrix4f[FACES];
    private static final FrustumIntersection[] FRUSTUM = new FrustumIntersection[FACES];
    private static final Matrix4f PROJECTION = new Matrix4f().perspective((float) (Math.PI / 2.0), 1F, NEAR, FAR);

    private static final RenderType[] LAYERS_TO_DRAW = {RenderType.solid(), RenderType.cutoutMipped(), RenderType.cutout()};

    static {
        for (int f = 0; f < FACES; f++) {
            int o = f * 3;
            VIEW[f] = new Matrix4f().lookAt(0F, 0F, 0F, FORWARD[o], FORWARD[o + 1], FORWARD[o + 2], UP[o], UP[o + 1], UP[o + 2]);
            FRUSTUM[f] = new FrustumIntersection(new Matrix4f(PROJECTION).mul(VIEW[f]));
        }
    }

    private record Snapshot(SectionRenderDispatcher.RenderSection section, SectionRenderDispatcher.CompiledSection compiled) {
    }

    private static ShaderInstance shader;
    private static int texture = -1;
    private static int framebuffer = -1;
    private static boolean broken;

    private static final BlockPos[] CACHED_POS = new BlockPos[BeaconLightMath.MAX_BEACONS];
    private static final double[] CACHED_X = new double[BeaconLightMath.MAX_BEACONS];
    private static final double[] CACHED_Y = new double[BeaconLightMath.MAX_BEACONS];
    private static final double[] CACHED_Z = new double[BeaconLightMath.MAX_BEACONS];
    private static final float[] CACHED_RANGE = new float[BeaconLightMath.MAX_BEACONS];
    @SuppressWarnings("unchecked")
    private static final List<Snapshot>[] CACHED_SECTIONS = new List[BeaconLightMath.MAX_BEACONS];
    private static Level cachedLevel;
    private static int cachedSlots;

    private BeaconShadowMaps() {
    }

    static boolean broken() {
        return broken;
    }

    static int texture() {
        return texture;
    }

    static void reset() {
        close();
        Arrays.fill(CACHED_POS, null);
        Arrays.fill(CACHED_SECTIONS, null);
        cachedLevel = null;
        cachedSlots = 0;
        broken = false;
    }

    static boolean run(Level level, Vec3 camera, List<BeaconLights.Entry> near, int count, float range) {
        if (broken || count <= 0) return false;
        try {
            if (!load()) return false;
            Minecraft minecraft = Minecraft.getInstance();
            int previousDraw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            int previousRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
            int[] viewport = new int[4];
            GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
            boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
            int[] scissorBox = new int[4];
            if (scissor) GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, scissorBox);
            int previousActive = GlStateManager._getActiveTexture();
            int previousTexture0 = RenderSystem.getShaderTexture(0);
            boolean rendered = false;
            try {
                if (cachedLevel != level) {
                    Arrays.fill(CACHED_POS, null);
                    Arrays.fill(CACHED_SECTIONS, null);
                    cachedLevel = level;
                    cachedSlots = 0;
                }
                if (cachedSlots != count) {
                    for (int s = count; s < cachedSlots && s < CACHED_POS.length; s++) {
                        CACHED_POS[s] = null;
                        CACHED_SECTIONS[s] = null;
                    }
                    cachedSlots = count;
                }
                RenderSystem.setShaderTexture(0, minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
                for (int slot = 0; slot < count; slot++) {
                    BeaconLights.Entry e = near.get(slot);
                    List<Snapshot> sections = sections(minecraft, e.pos(), range);
                    if (sections == null) {
                        broken = true;
                        return false;
                    }
                    boolean same = e.pos().equals(CACHED_POS[slot])
                            && CACHED_X[slot] == e.x() && CACHED_Y[slot] == e.y() && CACHED_Z[slot] == e.z()
                            && CACHED_RANGE[slot] == range && sameSections(CACHED_SECTIONS[slot], sections);
                    if (same) continue;
                    rendered = true;
                    renderBeacon(minecraft, e, slot, sections);
                    CACHED_POS[slot] = e.pos();
                    CACHED_X[slot] = e.x();
                    CACHED_Y[slot] = e.y();
                    CACHED_Z[slot] = e.z();
                    CACHED_RANGE[slot] = range;
                    CACHED_SECTIONS[slot] = sections;
                }
            } finally {
                if (scissor) RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
                else RenderSystem.disableScissor();
                GlStateManager._activeTexture(previousActive);
                RenderSystem.setShaderTexture(0, previousTexture0);
                if (rendered && shader != null) {
                    if (shader.CHUNK_OFFSET != null) {
                        shader.CHUNK_OFFSET.set(0F, 0F, 0F);
                        shader.CHUNK_OFFSET.upload();
                    }
                    shader.clear();
                }
                VertexBuffer.unbind();
                GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
                GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDraw);
                RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.depthMask(true);
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(GL11.GL_LEQUAL);
                RenderSystem.enableCull();
            }
            return true;
        } catch (RuntimeException | LinkageError ex) {
            broken = true;
            LOGGER.error("The beacon shadow pass failed; falling back to the beacon grid until the resources reload", ex);
            return false;
        }
    }

    private static boolean sameSections(List<Snapshot> a, List<Snapshot> b) {
        if (a == null || b == null || a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Snapshot x = a.get(i);
            Snapshot y = b.get(i);
            if (x.section != y.section || x.compiled != y.compiled) return false;
        }
        return true;
    }

    private static List<Snapshot> sections(Minecraft minecraft, BlockPos pos, float range) {
        ViewArea view;
        try {
            view = ((LevelRendererAccessor) (Object) minecraft.levelRenderer).zarya$getViewArea();
        } catch (LinkageError | ClassCastException e) {
            return null;
        }
        if (view == null) return null;
        double reach = Math.min(range, BeaconLightMath.RADIUS) + 0.75;
        int minX = (int) Math.floor(pos.getX() + 0.5 - reach);
        int maxX = (int) Math.floor(pos.getX() + 0.5 + reach);
        int minY = (int) Math.floor(pos.getY() + 0.5 - reach);
        int maxY = (int) Math.floor(pos.getY() + 0.5 + reach);
        int minZ = (int) Math.floor(pos.getZ() + 0.5 - reach);
        int maxZ = (int) Math.floor(pos.getZ() + 0.5 + reach);
        int sx0 = Math.floorDiv(minX, 16), sx1 = Math.floorDiv(maxX, 16);
        int sy0 = Math.floorDiv(minY, 16), sy1 = Math.floorDiv(maxY, 16);
        int sz0 = Math.floorDiv(minZ, 16), sz1 = Math.floorDiv(maxZ, 16);
        List<Snapshot> out = new ArrayList<>();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        ViewAreaAccessor accessor;
        try {
            accessor = (ViewAreaAccessor) view;
        } catch (ClassCastException e) {
            return null;
        }
        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sy = sy0; sy <= sy1; sy++) {
                for (int sz = sz0; sz <= sz1; sz++) {
                    at.set(sx * 16, sy * 16, sz * 16);
                    SectionRenderDispatcher.RenderSection section = accessor.zarya$getRenderSectionAt(at);
                    if (section == null) continue;
                    SectionRenderDispatcher.CompiledSection compiled = section.getCompiled();
                    if (compiled == null || compiled.hasNoRenderableLayers()) continue;
                    out.add(new Snapshot(section, compiled));
                }
            }
        }
        return out;
    }

    private static void renderBeacon(Minecraft minecraft, BeaconLights.Entry e, int slot, List<Snapshot> sections) {
        int baseLayer = slot * FACES;
        float lx = (float) e.x();
        float ly = (float) e.y();
        float lz = (float) e.z();
        float bx = (float) e.pos().getX() - lx;
        float by = (float) e.pos().getY() - ly;
        float bz = (float) e.pos().getZ() - lz;
        int previousDraw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        try {
            RenderSystem.disableScissor();
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
            GL11.glDrawBuffer(GL11.GL_NONE);
            GL11.glReadBuffer(GL11.GL_NONE);
            RenderSystem.viewport(0, 0, SIZE, SIZE);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            Glow.set(shader, "BlockMin", bx, by, bz);
            Glow.set(shader, "BlockMax", bx + 1F, by + 1F, bz + 1F);
            for (int face = 0; face < FACES; face++) {
                GL30.glFramebufferTextureLayer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, texture, 0, baseLayer + face);
                GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
                shader.setDefaultUniforms(VertexFormat.Mode.QUADS, VIEW[face], PROJECTION, minecraft.getWindow());
                shader.apply();
                Uniform offset = shader.CHUNK_OFFSET;
                FrustumIntersection frustum = FRUSTUM[face];
                for (Snapshot snapshot : sections) {
                    SectionRenderDispatcher.RenderSection section = snapshot.section;
                    AABB bb = section.getBoundingBox();
                    if (bb == null) continue;
                    if (!frustum.testAab((float) (bb.minX - lx), (float) (bb.minY - ly), (float) (bb.minZ - lz),
                            (float) (bb.maxX - lx), (float) (bb.maxY - ly), (float) (bb.maxZ - lz))) continue;
                    BlockPos origin = section.getOrigin();
                    if (offset != null) {
                        offset.set((float) (origin.getX() - lx), (float) (origin.getY() - ly), (float) (origin.getZ() - lz));
                        offset.upload();
                    }
                    boolean drew = false;
                    for (RenderType layer : LAYERS_TO_DRAW) {
                        if (snapshot.compiled.isEmpty(layer)) continue;
                        VertexBuffer buffer = section.getBuffer(layer);
                        if (buffer == null || buffer.isInvalid()) continue;
                        Glow.set(shader, "AlphaTest", layer == RenderType.solid() ? 0F : 1F);
                        Uniform alpha = shader.getUniform("AlphaTest");
                        if (alpha != null) alpha.upload();
                        buffer.bind();
                        buffer.draw();
                        drew = true;
                    }
                    if (drew) VertexBuffer.unbind();
                }
                if (offset != null) {
                    offset.set(0F, 0F, 0F);
                    offset.upload();
                }
            }
        } finally {
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDraw);
        }
    }

    private static boolean load() {
        if (shader != null && texture != -1 && framebuffer != -1) return true;
        try {
            if (shader == null) shader = Glow.shader(Minecraft.getInstance().getResourceManager(), "beacon_shadow", DefaultVertexFormat.BLOCK);
            if (texture == -1) createTexture();
            if (framebuffer == -1) createFramebuffer();
            return true;
        } catch (IOException | RuntimeException ex) {
            LOGGER.error("Cannot load the beacon shadow pass; the beacons use the grid until the resources reload", ex);
            close();
            broken = true;
            return false;
        }
    }

    private static void createTexture() {
        int previousActive = GlStateManager._getActiveTexture();
        GlStateManager._activeTexture(GL13.GL_TEXTURE0);
        int previous = GL11.glGetInteger(GL30.GL_TEXTURE_BINDING_2D_ARRAY);
        texture = GL11.glGenTextures();
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, texture);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL12.glTexImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0, GL30.GL_DEPTH_COMPONENT24, SIZE, SIZE, LAYERS, 0,
                GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, previous);
        GlStateManager._activeTexture(previousActive);
    }

    private static void createFramebuffer() {
        int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        framebuffer = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
        GL11.glDrawBuffer(GL11.GL_NONE);
        GL11.glReadBuffer(GL11.GL_NONE);
        GL30.glFramebufferTextureLayer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, texture, 0, 0);
        int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
        if (status != GL30.GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Beacon shadow framebuffer incomplete: " + status);
        }
    }

    private static void close() {
        if (shader != null) {
            shader.close();
            shader = null;
        }
        if (framebuffer != -1) {
            GL30.glDeleteFramebuffers(framebuffer);
            framebuffer = -1;
        }
        if (texture != -1) {
            GL11.glDeleteTextures(texture);
            texture = -1;
        }
    }
}
