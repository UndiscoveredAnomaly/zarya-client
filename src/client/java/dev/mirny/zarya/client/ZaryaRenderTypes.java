package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ZaryaRenderTypes extends RenderType {
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/white.png");
    private static final ResourceLocation DATUM_SCREEN =
            ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/datum_screensaver.png");

    private static final RenderType CASING = flat("zarya_casing", -1F, true, NO_TRANSPARENCY);
    private static final RenderType FACE = flat("zarya_face", -5F, false, TRANSLUCENT_TRANSPARENCY);
    private static final RenderType GLASS = flat("zarya_glass", -3F, true, NO_TRANSPARENCY);

    private static RenderType flat(String name, float units, boolean writeDepth, TransparencyStateShard transparency) {
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_TEXT_SHADER)
                        .setTextureState(new TextureStateShard(WHITE, false, false))
                        .setLightmapState(LIGHTMAP)
                        .setTransparencyState(transparency)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(writeDepth ? COLOR_DEPTH_WRITE : COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setLayeringState(new LayeringStateShard(name, () -> {
                            RenderSystem.polygonOffset(-1F, units);
                            RenderSystem.enablePolygonOffset();
                        }, () -> {
                            RenderSystem.polygonOffset(0F, 0F);
                            RenderSystem.disablePolygonOffset();
                        }))
                        .createCompositeState(false));
    }

    private static final Map<ResourceLocation, RenderType> RACK_LAMPS = new ConcurrentHashMap<>();

    public static RenderType rackLamps(ResourceLocation texture) {
        return RACK_LAMPS.computeIfAbsent(texture, t -> create("zarya_rack_lamps", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(OVERLAY)
                        .setLayeringState(new LayeringStateShard("zarya_rack_lamps", () -> {
                            RenderSystem.polygonOffset(-1F, -2F);
                            RenderSystem.enablePolygonOffset();
                        }, () -> {
                            RenderSystem.polygonOffset(0F, 0F);
                            RenderSystem.disablePolygonOffset();
                        }))
                        .createCompositeState(true)));
    }

    private static final ResourceLocation LABEL_SHEET = ResourceLocation.fromNamespaceAndPath("zarya", "textures/label/sheet.png");
    private static final ResourceLocation PLAIN_SHEET =
            ResourceLocation.fromNamespaceAndPath("zarya", "textures/label/sheet_plain.png");

    static ShaderInstance labelShader;

    private static final RenderType LABELS = labelType("zarya_labels", LABEL_SHEET, new ShaderStateShard(() -> labelShader));
    private static final RenderType PLAIN_LABELS = labelType("zarya_labels_plain", PLAIN_SHEET, RENDERTYPE_TEXT_SHADER);

    private static final RenderType STATION = labelType("zarya_station", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(dev.mirny.zarya.ZaryaMod.ID, "textures/label/station.png"),
            new ShaderStateShard(() -> labelShader));
    private static final RenderType PLAIN_STATION = labelType("zarya_station_plain", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(dev.mirny.zarya.ZaryaMod.ID, "textures/label/station_plain.png"),
            RENDERTYPE_TEXT_SHADER);

    private static RenderType labelType(String name, ResourceLocation sheet, ShaderStateShard shader) {
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(shader)
                        .setTextureState(new TextureStateShard(sheet, true, false))
                        .setLightmapState(LIGHTMAP)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setLayeringState(new LayeringStateShard(name, () -> {
                            RenderSystem.polygonOffset(-1F, -3F);
                            RenderSystem.enablePolygonOffset();
                        }, () -> {
                            RenderSystem.polygonOffset(0F, 0F);
                            RenderSystem.disablePolygonOffset();
                        }))
                        .createCompositeState(false));
    }

    static RenderType station() {
        return STATION;
    }

    static RenderType plainStation() {
        return PLAIN_STATION;
    }

    static RenderType labels() {
        return LABELS;
    }

    static RenderType plainLabels() {
        return PLAIN_LABELS;
    }

    private ZaryaRenderTypes() {
        super("zarya", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
        }, () -> {
        });
    }

    private static final RenderType CORE = create("zarya_core", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS,
            1 << 18, false, false,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_TEXT_SHADER)
                    .setTextureState(new TextureStateShard(WHITE, false, false))
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    public static RenderType core() {
        return CORE;
    }

    private static final RenderType CORE_FADE = create("zarya_core_fade", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS,
            1 << 18, false, true,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_TEXT_SHADER)
                    .setTextureState(new TextureStateShard(WHITE, false, false))
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    public static RenderType coreFade() {
        return CORE_FADE;
    }

    private static final ResourceLocation MOTE = ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/mote.png");

    private static RenderType additive(String name, ResourceLocation texture) {
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 1 << 18, false, false,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_TEXT_SHADER)
                        .setTextureState(new TextureStateShard(texture, true, false))
                        .setLightmapState(LIGHTMAP)
                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .createCompositeState(false));
    }

    private static final ResourceLocation LENS_STAR = ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/lens_star.png");
    private static final ResourceLocation LENS_STREAK = ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/lens_streak.png");

    private static RenderType flare(String name, ResourceLocation texture) {
        return create(name, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 1 << 12, false, false,
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_TEXT_SHADER)
                        .setTextureState(new TextureStateShard(texture, true, false))
                        .setLightmapState(LIGHTMAP)
                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .createCompositeState(false));
    }

    private static final RenderType FLARE_STAR = flare("zarya_core_lens_star", LENS_STAR);
    private static final RenderType FLARE_STREAK = flare("zarya_core_lens_streak", LENS_STREAK);

    public static RenderType lensStar() {
        return FLARE_STAR;
    }

    public static RenderType lensStreak() {
        return FLARE_STREAK;
    }

    private static final RenderType FIELD = additive("zarya_core_field", WHITE);
    private static final RenderType MOTES = additive("zarya_core_motes", MOTE);

    private static final RenderType SHOCKWAVE = additive("zarya_core_shockwave", WHITE);

    public static RenderType shockwave() {
        return SHOCKWAVE;
    }

    public static RenderType field() {
        return FIELD;
    }

    public static RenderType motes() {
        return MOTES;
    }

    private static final RenderType DATUM = create("zarya_datum_screen", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
            VertexFormat.Mode.QUADS, 1536, false, false,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_TEXT_SHADER)
                    .setTextureState(new TextureStateShard(DATUM_SCREEN, false, false))
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    public static RenderType datumScreen() {
        return DATUM;
    }

    public static RenderType casing() {
        return CASING;
    }

    public static RenderType glass() {
        return GLASS;
    }

    public static RenderType face() {
        return FACE;
    }

    private static final RenderType ZONE_LINES_THROUGH_WALLS = create("zarya_zone_lines_through_walls", DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES, 1536, false, false,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_LINES_SHADER)
                    .setLineState(new LineStateShard(java.util.OptionalDouble.empty()))
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    public static RenderType zoneLinesThroughWalls() {
        return ZONE_LINES_THROUGH_WALLS;
    }
}
