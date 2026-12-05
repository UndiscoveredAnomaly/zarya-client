package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.net.ZoneBordersPayload;
import dev.mirny.zarya.zone.ZoneBox;
import dev.mirny.zarya.zone.ZoneKind;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ZoneBorders {
    private static final float THROUGH_WALLS = 0.3F;
    private static final double LABEL_RANGE = 48;
    private static final int FULL_BRIGHT = 15728880;

    private record Outline(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int rgb) {
    }

    private record Label(double x, double y, double z, String text, int rgb) {
    }

    private ZoneBorders() {
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;
        String dimension = level.dimension().location().toString();

        List<Outline> outlines = new ArrayList<>();
        List<Label> labels = new ArrayList<>();
        collectBorders(dimension, outlines, labels);
        collectSelection(mc, dimension, outlines);
        if (outlines.isEmpty()) return;

        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        draw(buffers, ZaryaRenderTypes.zoneLinesThroughWalls(), pose, cam, outlines, THROUGH_WALLS);
        draw(buffers, RenderType.lines(), pose, cam, outlines, 1F);
        drawLabels(mc, buffers, pose, event.getCamera().rotation(), cam, labels);
    }

    private static void collectBorders(String dimension, List<Outline> outlines, List<Label> labels) {
        String filter = ClientZones.borders();
        if (filter.equals(ZoneBordersPayload.OFF)) return;
        ZoneMap zones = ClientZones.zones();
        for (ZoneKind kind : ZoneKind.values()) {
            if (!filter.equals(ZoneBordersPayload.ALL) && !filter.equals(kind.id)) continue;
            List<ZoneBox> boxes = zones.boxes(kind);
            for (int i = 0; i < boxes.size(); i++) {
                ZoneBox box = boxes.get(i);
                if (!box.dimension().equals(dimension)) continue;
                outlines.add(new Outline(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1, kind.rgb));
                String text = boxes.size() > 1 ? kind.display + " #" + (i + 1) : kind.display;
                labels.add(new Label((box.minX() + box.maxX() + 1) / 2.0, box.maxY() + 1.6, (box.minZ() + box.maxZ() + 1) / 2.0, text, kind.rgb));
            }
        }
    }

    private static void collectSelection(Minecraft mc, String dimension, List<Outline> outlines) {
        if (!holdingWand(mc) || !dimension.equals(ClientZones.selectionDimension())) return;
        BlockPos a = ClientZones.selectionA();
        BlockPos b = ClientZones.selectionB();
        if (a != null && b != null) {
            ZoneBox box = ZoneBox.of(dimension, a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ());
            outlines.add(new Outline(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1, 0xFFFFFF));
        }
        if (a != null) outlines.add(block(a, 0x55FF55));
        if (b != null) outlines.add(block(b, 0xFF5555));
    }

    private static Outline block(BlockPos pos, int rgb) {
        double e = 0.002;
        return new Outline(pos.getX() - e, pos.getY() - e, pos.getZ() - e, pos.getX() + 1 + e, pos.getY() + 1 + e, pos.getZ() + 1 + e, rgb);
    }

    private static boolean holdingWand(Minecraft mc) {
        return mc.player.getMainHandItem().is(ZaryaMod.ZONE_WAND.get()) || mc.player.getOffhandItem().is(ZaryaMod.ZONE_WAND.get());
    }

    private static void draw(MultiBufferSource.BufferSource buffers, RenderType type, PoseStack pose, Vec3 cam, List<Outline> outlines, float alpha) {
        VertexConsumer lines = buffers.getBuffer(type);
        for (Outline o : outlines) {
            float r = (o.rgb >> 16 & 0xFF) / 255F;
            float g = (o.rgb >> 8 & 0xFF) / 255F;
            float b = (o.rgb & 0xFF) / 255F;
            LevelRenderer.renderLineBox(pose, lines, o.minX - cam.x, o.minY - cam.y, o.minZ - cam.z,
                    o.maxX - cam.x, o.maxY - cam.y, o.maxZ - cam.z, r, g, b, alpha);
        }
        buffers.endBatch(type);
    }

    private static void drawLabels(Minecraft mc, MultiBufferSource.BufferSource buffers, PoseStack pose,
                                   org.joml.Quaternionf rotation, Vec3 cam, List<Label> labels) {
        Font font = mc.font;
        for (Label label : labels) {
            double dx = label.x - cam.x;
            double dy = label.y - cam.y;
            double dz = label.z - cam.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > LABEL_RANGE * 2) continue;
            float scale = 0.025F * (float) Math.max(1.0, distance / 10.0);
            pose.pushPose();
            pose.translate(dx, dy, dz);
            pose.mulPose(rotation);
            pose.scale(scale, -scale, scale);
            Matrix4f matrix = pose.last().pose();
            Component text = Component.literal(label.text);
            font.drawInBatch(text, -font.width(text) / 2F, 0F, 0xFF000000 | label.rgb, false, matrix, buffers,
                    Font.DisplayMode.SEE_THROUGH, 0x60000000, FULL_BRIGHT);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
