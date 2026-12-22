package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.common.AlertCode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.NativeImage;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

public final class BeaconLights {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int SOLID = 0xFFFFFFFF;
    private static final int EMPTY = 0xFF000000;
    static final double LAMP_OFFSET = (5.3 - 8) / 16;

    record Entry(BlockPos pos, double x, double y, double z, double[] u, double[] v, double[] axis, double angle,
                 float level, boolean omni, int rgb) {
    }

    private static final Map<Long, Entry> ENTRIES = new LinkedHashMap<>();
    private static final BeaconOcclusion.Grid[] SLOT_GRID = new BeaconOcclusion.Grid[BeaconLightMath.MAX_BEACONS];
    private static final int[] SLOT_VERSION = new int[BeaconLightMath.MAX_BEACONS];
    private static final float[] DATA = new float[BeaconLightMath.MAX_BEACONS * BeaconLightMath.STRIDE];

    private static ShaderInstance shader;
    private static DynamicTexture atlas;
    private static RenderTarget scene;
    private static boolean broken;

    private BeaconLights() {
    }

    public static void submit(BlockPos pos, Quaternionf turn, double outset, BeaconLook.Frame frame, int rgb) {
        if (broken || !BeaconLightSettings.enabled() || frame.level() < 0.01F) return;
        Vector3f u = turn.transform(new Vector3f(1, 0, 0));
        Vector3f v = turn.transform(new Vector3f(0, 0, 1));
        Vector3f axis = turn.transform(new Vector3f(0, 1, 0));
        double x = pos.getX() + 0.5 + axis.x * (LAMP_OFFSET + outset);
        double y = pos.getY() + 0.5 + axis.y * (LAMP_OFFSET + outset);
        double z = pos.getZ() + 0.5 + axis.z * (LAMP_OFFSET + outset);
        ENTRIES.put(pos.asLong(), new Entry(pos.immutable(), x, y, z, new double[]{u.x, u.y, u.z}, new double[]{v.x, v.y, v.z},
                new double[]{axis.x, axis.y, axis.z}, Math.toRadians(frame.angle()), frame.level(), !frame.sweeping(), rgb));
    }

    static void beginFrame() {
        ENTRIES.clear();
    }

    static void reset() {
        closeShader();
        if (atlas != null) {
            atlas.close();
            atlas = null;
        }
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
        java.util.Arrays.fill(SLOT_GRID, null);
        BeaconOcclusion.reset();
        BeaconShadowMaps.reset();
        BeaconVisibility.reset();
        ENTRIES.clear();
        broken = false;
    }

    static void run(Matrix4f modelView, Matrix4f projection) {
        try {
            if (ENTRIES.isEmpty() || broken || !BeaconLightSettings.enabled() || !load()) return;
            draw(modelView, IrisMatrices.projection(projection));
        } catch (RuntimeException e) {
            broken = true;
            LOGGER.error("The beacon light pass failed; the beacon light is off until the resources reload", e);
        } finally {
            ENTRIES.clear();
        }
    }

    static String status() {
        String occlusion = ShaderPacks.inUse() ? "grid (shader pack in use)"
                : BeaconShadowMaps.broken() ? "grid (shadow pass failed)" : "cube maps";
        return String.format(java.util.Locale.ROOT, "Beacon light: %s, gain %.2f, peak %.2f, floor %.2f, range %.1f, beam %.1f deg, spread %.1f deg, ambient %.2f, blend %s,"
                        + " debug %d, occlusion %s, projection from %s%s", BeaconLightSettings.enabled() ? "on" : "off", BeaconLightSettings.gain(),
                BeaconLightSettings.peak(), BeaconLightSettings.floor(), BeaconLightSettings.range(), BeaconLightSettings.beam(), BeaconLightSettings.spread(), BeaconLightSettings.ambient(),
                BeaconLightSettings.blend().name().toLowerCase(java.util.Locale.ROOT), BeaconLightSettings.debug(), occlusion,
                IrisMatrices.used() ? "Iris" : "the level render", broken ? " (broken until the resources reload)" : "");
    }

    private static void draw(Matrix4f modelView, Matrix4f projection) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        RenderTarget main = minecraft.getMainRenderTarget();
        int width = main.width;
        int height = main.height;
        if (level == null || width <= 0 || height <= 0) return;
        Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();

        List<Entry> near = select(camera);
        int count = near.size();
        if (count == 0) return;
        float range = BeaconLightSettings.range();
        boolean shadows = !ShaderPacks.inUse() && BeaconShadowMaps.run(level, camera, near, count, range);
        java.util.Arrays.fill(DATA, 0F);
        int used;
        if (shadows) {
            used = count;
            for (int i = 0; i < count; i++) {
                Entry e = near.get(i);
                int rgb = e.rgb();
                BeaconLightMath.pack(DATA, i, new double[]{e.x() - camera.x, e.y() - camera.y, e.z() - camera.z}, range,
                        new float[]{((rgb >> 16) & 0xFF) / 255F, ((rgb >> 8) & 0xFF) / 255F, (rgb & 0xFF) / 255F}, e.level(),
                        BeaconLightMath.beam(e.u(), e.v(), e.angle()), e.axis(), e.omni(), new double[]{0, 0, 0}, i * BeaconLightMath.SHADOW_FACES);
            }
        } else {
            ensureAtlas();
            BeaconOcclusion.beginPass(count);
            BeaconOcclusion.Grid[] grids = new BeaconOcclusion.Grid[count];
            int[] slotOf = new int[count];
            boolean[] taken = new boolean[BeaconLightMath.MAX_BEACONS];
            for (int i = 0; i < count; i++) {
                grids[i] = BeaconOcclusion.grid(level, near.get(i).pos());
                slotOf[i] = -1;
                for (int s = 0; s < taken.length; s++) {
                    if (!taken[s] && SLOT_GRID[s] == grids[i]) {
                        slotOf[i] = s;
                        taken[s] = true;
                        break;
                    }
                }
            }
            for (int i = 0; i < count; i++) {
                for (int s = 0; s < taken.length && slotOf[i] < 0; s++) {
                    if (!taken[s]) {
                        slotOf[i] = s;
                        taken[s] = true;
                    }
                }
            }
            boolean changed = false;
            used = 0;
            for (int i = 0; i < count; i++) {
                Entry e = near.get(i);
                if (!grids[i].ready) continue;
                int slot = slotOf[i];
                used = Math.max(used, slot + 1);
                if (SLOT_GRID[slot] != grids[i] || SLOT_VERSION[slot] != grids[i].version) {
                    writeSlot(slot, grids[i]);
                    SLOT_GRID[slot] = grids[i];
                    SLOT_VERSION[slot] = grids[i].version;
                    changed = true;
                }
                int rgb = e.rgb();
                BeaconLightMath.pack(DATA, slot, new double[]{e.x() - camera.x, e.y() - camera.y, e.z() - camera.z}, range,
                        new float[]{((rgb >> 16) & 0xFF) / 255F, ((rgb >> 8) & 0xFF) / 255F, (rgb & 0xFF) / 255F}, e.level(),
                        BeaconLightMath.beam(e.u(), e.v(), e.angle()), e.axis(), e.omni(),
                        new double[]{e.pos().getX() - BeaconLightMath.RADIUS - camera.x, e.pos().getY() - BeaconLightMath.RADIUS - camera.y,
                                e.pos().getZ() - BeaconLightMath.RADIUS - camera.z}, 0);
            }
            if (changed) atlas.upload();
        }

        int previousFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int previousRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        try {
            boolean compose = BeaconLightSettings.blend() == BeaconLightSettings.Blend.MULTIPLY;
            if (compose) copyScene(main, width, height);
            main.bindWrite(true);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            int debug = BeaconLightSettings.debug();
            if (debug == 1 || debug == 2 || compose) {
                RenderSystem.disableBlend();
            } else {
                RenderSystem.enableBlend();
                switch (BeaconLightSettings.blend()) {
                    case MULTIPLY -> {
                    }
                    case SCREEN -> RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE);
                    case ADD -> RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                }
            }
            if (compose) RenderSystem.setShaderTexture(0, scene.getColorTextureId());
            RenderSystem.setShaderTexture(1, main.getDepthTextureId());
            RenderSystem.setShaderTexture(2, shadows ? 0 : atlas.getId());
            RenderSystem.setShaderTexture(3, 0);

            Uniform beacons = shader.getUniform("Beacons");
            if (beacons != null) beacons.set(DATA);
            Glow.set(shader, "Count", used);
            Glow.set(shader, "Proj", projection.m00(), projection.m11(), projection.m20(), projection.m21());
            Glow.set(shader, "Proj2", projection.m22(), projection.m32());
            Glow.set(shader, "Right", modelView.m00(), modelView.m10(), modelView.m20());
            Glow.set(shader, "Up", modelView.m01(), modelView.m11(), modelView.m21());
            Glow.set(shader, "Back", modelView.m02(), modelView.m12(), modelView.m22());
            Glow.set(shader, "CamFrac", (float) (camera.x - Math.floor(camera.x)), (float) (camera.y - Math.floor(camera.y)),
                    (float) (camera.z - Math.floor(camera.z)));
            Glow.set(shader, "PixelAngle", 2F / (height * projection.m11()));
            Glow.set(shader, "BeamK", (float) BeaconLightMath.beamK(BeaconLightSettings.beam()));
            Glow.set(shader, "SpreadTan", (float) BeaconLightMath.spreadTan(BeaconLightSettings.spread()));
            Glow.set(shader, "Ambient", BeaconLightSettings.ambient());
            Glow.set(shader, "Gain", BeaconLightSettings.gain());
            Glow.set(shader, "Peak", BeaconLightSettings.peak());
            Glow.set(shader, "Floor", BeaconLightSettings.floor());
            Glow.set(shader, "Compose", compose ? 1F : 0F);
            Glow.set(shader, "Debug", debug);
            Glow.set(shader, "UseShadows", shadows ? 1F : 0F);
            Glow.set(shader, "ShadowNear", BeaconLightMath.SHADOW_NEAR);
            Glow.set(shader, "ShadowFar", BeaconLightMath.SHADOW_FAR);
            RenderSystem.setShader(() -> shader);
            if (shadows) bindShadowArray(BeaconShadowMaps.texture());
            Glow.fullscreen();
        } finally {
            if (shadows) bindShadowArray(0);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
            GlStateManager._glBindFramebuffer(36160, previousFramebuffer);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();
        }
    }

    private static List<Entry> select(Vec3 camera) {
        double limit = BeaconLightSettings.DISTANCE + BeaconLightSettings.range();
        double limit2 = limit * limit;
        List<Entry> near = new ArrayList<>(BeaconLightMath.MAX_BEACONS);
        for (Entry e : ENTRIES.values()) {
            double d2 = sq(e.x() - camera.x) + sq(e.y() - camera.y) + sq(e.z() - camera.z);
            if (d2 > limit2) continue;
            int at = near.size();
            if (at == BeaconLightMath.MAX_BEACONS) {
                if (d2 >= distance2(near.get(at - 1), camera)) continue;
                at--;
            }
            while (at > 0 && distance2(near.get(at - 1), camera) > d2) at--;
            near.add(at, e);
            if (near.size() > BeaconLightMath.MAX_BEACONS) near.remove(near.size() - 1);
        }
        return near;
    }

    private static double distance2(Entry e, Vec3 camera) {
        return sq(e.x() - camera.x) + sq(e.y() - camera.y) + sq(e.z() - camera.z);
    }

    private static void bindShadowArray(int id) {
        int previousActive = GlStateManager._getActiveTexture();
        GlStateManager._activeTexture(GL13.GL_TEXTURE0 + 3);
        GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, id);
        GlStateManager._activeTexture(previousActive);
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

    private static void ensureAtlas() {
        if (atlas != null) return;
        atlas = new DynamicTexture(BeaconLightMath.ATLAS_WIDTH, BeaconLightMath.ATLAS_HEIGHT, true);
        NativeImage image = atlas.getPixels();
        for (int y = 0; y < BeaconLightMath.ATLAS_HEIGHT; y++) {
            for (int x = 0; x < BeaconLightMath.ATLAS_WIDTH; x++) image.setPixelRGBA(x, y, EMPTY);
        }
        atlas.setFilter(false, false);
        atlas.upload();
    }

    private static void writeSlot(int slot, BeaconOcclusion.Grid grid) {
        NativeImage image = atlas.getPixels();
        for (int y = 0; y < BeaconLightMath.GRID; y++) {
            for (int z = 0; z < BeaconLightMath.GRID; z++) {
                for (int x = 0; x < BeaconLightMath.GRID; x++) {
                    image.setPixelRGBA(BeaconLightMath.atlasX(x, z), BeaconLightMath.atlasY(slot, y),
                            grid.solid[BeaconLightMath.cell(x, y, z)] ? SOLID : EMPTY);
                }
            }
        }
    }

    private static boolean load() {
        if (shader != null) return true;
        try {
            shader = Glow.shader(Minecraft.getInstance().getResourceManager(), "beacon_light", DefaultVertexFormat.POSITION_TEX);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot load the beacon light shader; the beacon light is off until the resources reload", e);
            closeShader();
            broken = true;
            return false;
        }
    }

    private static void closeShader() {
        if (shader != null) shader.close();
        shader = null;
    }

    private static double sq(double v) {
        return v * v;
    }
}
