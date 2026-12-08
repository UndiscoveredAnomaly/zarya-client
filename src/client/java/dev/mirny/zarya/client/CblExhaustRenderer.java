package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.CblExhaustBE;
import dev.mirny.zarya.block.CblExhaustBlock;
import dev.mirny.zarya.block.CblGasPoints;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

public class CblExhaustRenderer implements BlockEntityRenderer<CblExhaustBE> {
    public CblExhaustRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CblExhaustBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(CblExhaustBlock.MODEL);
        if (model == null) return;
        BlockState state = be.getBlockState();
        int light = LevelRenderer.getLightColor(level, be.getBlockPos());

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(CblGasPoints.exhaustYaw(state.getValue(CblExhaustBlock.FACING))));
        if (state.getValue(CblExhaustBlock.HALF) == Half.TOP) pose.mulPose(Axis.ZP.rotationDegrees(180F));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < model.partNames.length; p++) {
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight);
            }
        }
        pose.popPose();
    }
}
