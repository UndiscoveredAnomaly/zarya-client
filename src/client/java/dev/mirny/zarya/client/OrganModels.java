package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineKind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

final class OrganModels {
    static final String MODEL = "organs";
    static final List<String> KINDS = List.of("heart", "lungs", "liver", "stomach");
    private static final float[][] TRAY = {{4.6F, 9.25F, 4.8F}, {7.9F, 9.25F, 4.8F}, {11.2F, 9.25F, 4.8F}};
    private static final float[][] SHELF = {{12.5F, 15.95F, 5.4F}, {9.5F, 15.95F, 5.4F}, {6.5F, 15.95F, 5.4F}, {3.5F, 15.95F, 5.4F},
            {12.5F, 15.95F, 9.6F}, {9.5F, 15.95F, 9.6F}, {6.5F, 15.95F, 9.6F}, {3.5F, 15.95F, 9.6F}};
    private static final float SMALL = 2.7F;
    private static final float[] VAT = {23.1F, 16, 8.6F};
    private static final float GROWN = 6;
    private static final float SEED = 0.15F;
    private static final double GROW_TICKS = 60;
    private static final Map<String, float[]> BOUNDS = new HashMap<>();

    private OrganModels() {
    }

    static void draw(MachineBE be, PoseStack pose, MultiBufferSource buffers, int light, double step) {
        boolean grower = be.kind() == MachineKind.ORGAN_GROWER;
        if (!grower && be.kind() != MachineKind.BLOOD_FRIDGE) return;
        float[][] places = grower ? TRAY : SHELF;
        for (int i = 0; i < places.length; i++) {
            for (String kind : KINDS) if (be.open("organ" + i + ":" + kind)) one(kind, pose, buffers, light, places[i], SMALL, false, 12 * (i % 3 - 1));
        }
        if (!grower) return;
        String growing = KINDS.stream().filter(kind -> be.open("grows:" + kind)).findFirst().orElse(null);
        be.shownDoor[0] = growing == null ? 0 : be.running() ? Math.min(1, be.shownDoor[0] + step / GROW_TICKS) : be.shownDoor[0];
        if (growing != null) one(growing, pose, buffers, light, VAT, GROWN * (float) (SEED + (1 - SEED) * be.shownDoor[0]), true, 0);
    }

    private static void one(String kind, PoseStack pose, MultiBufferSource buffers, int light, float[] at, float size, boolean centred, float yaw) {
        PanelModel model = PanelModel.get(MODEL);
        int part = model == null ? -1 : model.part(kind);
        if (part < 0) return;
        float[] box = BOUNDS.computeIfAbsent(kind, k -> MachineItemRenderer.measure(model, List.of(part)));
        float scale = size / Math.max(box[3] - box[0], Math.max(box[4] - box[1], box[5] - box[2]));
        pose.pushPose();
        pose.translate(at[0], at[1], at[2]);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.scale(scale, scale, scale);
        pose.translate(-(box[0] + box[3]) / 2, centred ? -(box[1] + box[4]) / 2 : -box[1], -(box[2] + box[5]) / 2);
        for (int t = 0; t < model.textures.length; t++) {
            float[] quads = model.parts[part][t];
            if (quads.length > 0) PanelRenderer.write(buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t])), pose.last(), quads, 0, 0, 0, null, 0, 0, light);
        }
        pose.popPose();
    }
}
