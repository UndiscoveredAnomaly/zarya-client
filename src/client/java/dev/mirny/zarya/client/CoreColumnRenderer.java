package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.block.CoreColumnBE;
import dev.mirny.zarya.common.PlantControl;
import dev.mirny.zarya.common.PlantFlag;
import dev.mirny.zarya.common.PlantView;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

public class CoreColumnRenderer implements BlockEntityRenderer<CoreColumnBE> {
    private static final float TIP = 216;
    private static final float BEAM = 0.9F;
    private static final int BEAM_COLOUR = 0xFF9FD4FF;
    private static final int LAMP_COLOUR = 0xFF6FC4FF;
    private static final int MIN_LIGHT = 9;

    public CoreColumnRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CoreColumnBE be) {
        return new AABB(be.getBlockPos()).inflate(4, 15, 4);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public void render(CoreColumnBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        if (be.getLevel() == null) return;
        boolean upper = be.upper();
        PanelModel model = PanelModel.get(upper ? "core_column_upper" : "core_column_lower");
        if (model == null) return;
        PlantView v = ClientPlant.get();
        double ram = be.ram(partialTick);
        float shift = (float) (upper ? ram : -ram) * 16;

        int packed = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(upper ? -4 : 4));
        int light = LightTexture.pack(Math.max(LightTexture.block(packed), MIN_LIGHT), LightTexture.sky(packed));
        pose.pushPose();
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        int part = model.part("ram");
        for (int t = 0; t < model.textures.length; t++) {
            if (model.parts[part][t].length == 0) continue;
            PanelRenderer.write(buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t])), pose.last(), model.parts[part][t], 0, shift, 0, null, 0, 0, light);
        }
        boolean on = v.is(PlantFlag.INJECTING) && v.get(upper ? PlantControl.UPPER_INJECTOR : PlantControl.LOWER_INJECTOR) == 1;
        if (on) {
            int lamps = model.part("lamps");
            for (int t = 0; t < model.textures.length; t++) {
                if (model.parts[lamps][t].length > 0) shell(buffers.getBuffer(ZaryaRenderTypes.casing()), pose.last(), model.parts[lamps][t], LAMP_COLOUR);
            }
            float tip = (upper ? 16 - TIP : TIP) + shift;
            float core = upper ? 16 - TIP : TIP;
            if (Math.abs(tip - core) > 0.5F) beam(buffers.getBuffer(ZaryaRenderTypes.casing()), pose.last(), tip, core);
        }
        pose.popPose();
    }

    private static void beam(VertexConsumer vc, PoseStack.Pose pose, float from, float to) {
        for (int k = 0; k < 4; k++) {
            double a = Math.PI * k / 2 + Math.PI / 4;
            double b = a + Math.PI / 2;
            float x0 = 8 + (float) Math.cos(a) * BEAM;
            float z0 = 8 + (float) Math.sin(a) * BEAM;
            float x1 = 8 + (float) Math.cos(b) * BEAM;
            float z1 = 8 + (float) Math.sin(b) * BEAM;
            point(vc, pose, x0, from, z0, BEAM_COLOUR);
            point(vc, pose, x1, from, z1, BEAM_COLOUR);
            point(vc, pose, x1, to, z1, BEAM_COLOUR);
            point(vc, pose, x0, to, z0, BEAM_COLOUR);
        }
    }

    private static void shell(VertexConsumer vc, PoseStack.Pose pose, float[] data, int argb) {
        for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
            for (int i = 0; i < 4; i++) {
                int o = q + i * 5;
                point(vc, pose, data[o] + data[q + 20] * 0.1F, data[o + 1] + data[q + 21] * 0.1F, data[o + 2] + data[q + 22] * 0.1F, argb);
            }
        }
    }

    private static void point(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, int argb) {
        vc.addVertex(pose, x, y, z).setColor(argb).setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
    }
}
