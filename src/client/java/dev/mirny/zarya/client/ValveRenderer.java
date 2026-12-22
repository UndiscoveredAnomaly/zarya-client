package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.ValveBE;
import dev.mirny.zarya.block.ValveBlock;
import dev.mirny.zarya.block.ValveKind;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ValveRenderer implements BlockEntityRenderer<ValveBE> {
    private static final int MIN_BLOCK_LIGHT = 9;

    public ValveRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(ValveBE be) {
        return new AABB(be.getBlockPos()).inflate(1.5);
    }

    private static int light(Level level, BlockPos pos) {
        int packed = LevelRenderer.getLightColor(level, pos);
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    @Override
    public void render(ValveBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        ValveKind kind = be.kind();
        PanelModel model = PanelModel.get(kind.model());
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(ValveBlock.FACING);
        int light = light(level, be.getBlockPos());
        int wheel = model.part("wheel");
        float[] mid = kind.middle();
        float[] pivot = kind.wheelPivot();
        float degrees = kind.functional() ? be.shownTurn(AnimClock.ticks(level.getGameTime(), partialTick)) * ValveBE.TURNS * 360F : 0F;

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-mid[0] / 16F, -mid[1] / 16F, -mid[2] / 16F);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < model.partNames.length; p++) {
                if (p == wheel) continue;
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight);
            }
        }

        if (wheel >= 0) {
            pose.pushPose();
            pose.translate(pivot[0], pivot[1], pivot[2]);
            pose.mulPose(Axis.ZP.rotationDegrees(-degrees));
            pose.translate(-pivot[0], -pivot[1], -pivot[2]);
            for (int t = 0; t < model.textures.length; t++) {
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
                PanelRenderer.write(vc, pose.last(), model.parts[wheel][t], 0, 0, 0, null, 0, 0, quadLight);
            }
            pose.popPose();
        }
        pose.popPose();
    }
}
