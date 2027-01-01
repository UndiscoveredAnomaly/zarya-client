package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.common.Annunciator;
import dev.mirny.zarya.common.PlantPanel;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;
import dev.mirny.zarya.panel.LitShape;
import dev.mirny.zarya.panel.SevenSegment;
import dev.mirny.zarya.panel.Station;
import dev.mirny.zarya.panel.StationLook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

final class StationRenderer {
    private static final ResourceLocation PARTS = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/panel/station/parts.png");
    private static final int COLUMNS = 8;
    private static final int ROWS = 4;
    private static final int LIT_RED = 15, LIT_GREEN = 16, LIT_AMBER = 17, LIT_BAR = 18, TILE_RED = 21, TILE_AMBER = 22, TILE_BLUE = 23, LIT_WHITE = 19;
    private static final float TILE_FOOT = 0.04F;
    private static final int WHITE = 0xFFECEEF0;
    private static final int CODE = 0xFF60EC80;
    private static final int DIGITS = 0xFF0AD07C;
    private static final double TEXT_RANGE = 40;

    private StationRenderer() {
    }

    static void draw(ConsoleBE console, PoseStack.Pose pose, MultiBufferSource buffers, int light, long now, double seconds) {
        Station station = console.def().station();
        PlantPanel panel = PlantPanel.byId(station.id());
        PlantView view = ClientPlant.get();
        StationMotion motion = StationMotion.of(console.def(), console.getBlockPos());
        motion.update(console, view, now, seconds);

        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(PARTS));
        PanelModel model = PanelModel.get(station.id());
        if (model == null) return;
        int sheet = model.textures.length - 1;
        for (int i = 0; i < station.spots().size(); i++) {
            Station.Spot spot = station.spots().get(i);
            boolean needle = spot.kind() == Station.Kind.NEEDLE;
            if (!needle && !motion.moving(i, seconds)) continue;
            float[] values = needle ? new float[]{view.is(dev.mirny.zarya.common.PlantFlag.BUS_ESSENTIAL) ? -ClientPlant.shown(PlantValue.PHASE) : 0} : motion.values(i, seconds);
            for (int p = 0; p < spot.parts().size(); p++) {
                int part = model.part(spot.parts().get(p).name());
                if (part < 0) continue;
                PanelRenderer.write(vc, pose, StationPose.move(station, spot, spot.parts().get(p), values[p], model.parts[part][sheet]),
                        0, 0, 0, null, 0, 0, light);
            }
        }
        boolean powered = StationLook.powered(panel, view);
        if (!powered) return;
        for (Station.Lamp l : station.lamps()) {
            if (StationLook.lamp(l, view, seconds)) LitShape.lamp(sink(vc, pose, station.plane(l.onDeck()), lit(l.colour())), l.a0(), l.a1(), l.b0(), l.b1(), l.h());
        }
        for (int i = 0; i < station.spots().size(); i++) {
            Station.Spot spot = station.spots().get(i);
            if (StationLook.lit(spot, view)) LitShape.cap(sink(vc, pose, station.plane(spot.onDeck()), LIT_WHITE), spot.a(), spot.b(), motion.values(i, seconds)[0]);
        }
        for (Station.Light l : station.lights()) {
            if (StationLook.light(l, view)) LitShape.block(sink(vc, pose, station.plane(l.onDeck()), lit(l.colour())), l.a0(), l.a1(), l.b0(), l.b1(), TILE_FOOT, l.h() + LitShape.SKIN, 0);
        }
        for (Station.Tile t : station.tiles()) {
            if (StationLook.tile(panel, t.alarm(), view, seconds)) {
                int paint = t.alarm().colour == Annunciator.Colour.RED ? TILE_RED : t.alarm().colour == Annunciator.Colour.AMBER ? TILE_AMBER : TILE_BLUE;
                LitShape.block(sink(vc, pose, station.back(), paint), t.a0(), t.a1(), t.b0(), t.b1(), TILE_FOOT, t.h(), 0);
            }
        }
        for (Station.Read r : station.reads()) {
            if (r.led()) SevenSegment.draw(digits(vc, pose, station.plane(r.onDeck())), StationLook.text(r, view, ClientPlant::shown), r.a(), r.b(), r.size(), r.h() + 0.008F);
            if (r.bar()) {
                float cut = r.bar0() + (r.bar1() - r.bar0()) * StationLook.fill(r, StationLook.number(r, ClientPlant::shown));
                if (cut > r.bar0()) glow(vc, pose, station.plane(r.onDeck()), r.bar0(), cut, r.barB0(), r.barB1(), r.h() + 0.006F, LIT_BAR);
            }
        }
        if (far(console)) return;
        VertexConsumer text = buffers.getBuffer(ShaderPacks.inUse() ? ZaryaRenderTypes.plainStation() : ZaryaRenderTypes.station());
        for (Station.Read r : station.reads()) {
            if (r.led()) continue;
            String s = StationLook.text(r, view, ClientPlant::shown);
            StationGlyphs.draw(text, pose, station.plane(r.onDeck()), s, r.a(), r.b(), r.size(), r.h() + 0.008F, r.widest(), r.value().equals("CODE") ? CODE : WHITE);
        }
    }

    private static boolean far(ConsoleBE console) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return eye.distanceToSqr(Vec3.atCenterOf(console.getBlockPos())) > TEXT_RANGE * TEXT_RANGE;
    }

    private static int lit(Station.Colour c) {
        return switch (c) {
            case RED -> LIT_RED;
            case GREEN -> LIT_GREEN;
            case AMBER -> LIT_AMBER;
        };
    }

    private static void glow(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane, float a0, float a1, float b0, float b1, float h, int paint) {
        float u = (paint % COLUMNS + 0.5F) / COLUMNS;
        float v = (paint / COLUMNS + 0.5F) / ROWS;
        point(vc, pose, plane, a0, b0, h, u, v, 0xFFFFFFFF);
        point(vc, pose, plane, a1, b0, h, u, v, 0xFFFFFFFF);
        point(vc, pose, plane, a1, b1, h, u, v, 0xFFFFFFFF);
        point(vc, pose, plane, a0, b1, h, u, v, 0xFFFFFFFF);
    }

    private static LitShape.Sink digits(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane) {
        float u = (LIT_WHITE % COLUMNS + 0.5F) / COLUMNS;
        float v = (LIT_WHITE / COLUMNS + 0.5F) / ROWS;
        return (a, b, h, shade) -> point(vc, pose, plane, a, b, h, u, v, DIGITS);
    }

    private static LitShape.Sink sink(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane, int paint) {
        float u = (paint % COLUMNS + 0.5F) / COLUMNS;
        float v = (paint / COLUMNS + 0.5F) / ROWS;
        return (a, b, h, shade) -> {
            int c = Math.round(shade * 255);
            point(vc, pose, plane, a, b, h, u, v, 0xFF000000 | c << 16 | c << 8 | c);
        };
    }

    private static void point(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane, float a, float b, float h, float u, float v, int colour) {
        vc.addVertex(pose, plane.x(a), plane.y(b, h), plane.z(b, h)).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
