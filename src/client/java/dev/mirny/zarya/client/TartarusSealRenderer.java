package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.TartarusSealBE;
import dev.mirny.zarya.block.TartarusSealBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TartarusSealRenderer implements BlockEntityRenderer<TartarusSealBE> {
    private static final double REACH = 32;
    private static final double MILLIS_PER_TICK = 50;

    public TartarusSealRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(TartarusSealBE be) {
        return new AABB(be.getBlockPos()).inflate(REACH);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public void render(TartarusSealBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        TartarusSealModel model = TartarusSealModel.get();
        if (model == null) return;
        double elapsed = (AnimClock.ticks(level.getGameTime(), partialTick) - be.changedAt()) * MILLIS_PER_TICK;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(270F - be.getBlockState().getValue(TartarusSealBlock.FACING).toYRot()));
        pose.translate(0, 0, 0.5);
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TartarusSealModel.TEXTURE)), packedLight, elapsed, !be.isOpen());
        pose.popPose();
    }
}
