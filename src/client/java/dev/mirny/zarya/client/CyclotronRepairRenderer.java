package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.CyclotronRepairBE;
import dev.mirny.zarya.block.CyclotronRepairBlock;
import dev.mirny.zarya.block.CyclotronRepairPoints;
import dev.mirny.zarya.block.RfSwap;
import dev.mirny.zarya.common.CyclotronParts;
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

public class CyclotronRepairRenderer implements BlockEntityRenderer<CyclotronRepairBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float SLIDE = 18;

    public CyclotronRepairRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CyclotronRepairBE be) {
        return new AABB(be.getBlockPos()).inflate(3);
    }

    private static int light(Level level, BlockPos pos) {
        int packed = LevelRenderer.getLightColor(level, pos);
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    private static String[] parts(CyclotronRepairBE be) {
        if (be.block().kind() != CyclotronParts.Kind.RF_DRIVE) return new String[]{"static", be.damaged ? "bad" : "ok"};
        if (!be.damaged) return new String[]{"module"};
        return switch (be.swap().phase()) {
            case EMPTY -> new String[]{"scorch_marks"};
            case SLIDING_IN -> new String[]{"module", "scorch_marks"};
            default -> new String[]{"module_burnt", "scorch_marks"};
        };
    }

    @Override
    public void render(CyclotronRepairBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        CyclotronRepairBlock block = be.block();
        PanelModel model = PanelModel.get(block.model());
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(CyclotronRepairBlock.FACING);
        int light = light(level, be.getBlockPos());
        String[] shown = parts(be);
        RfSwap swap = be.swap();
        float slide = swap.moving() ? -SLIDE * swap.out(AnimClock.ticks(level.getGameTime(), partialTick) - be.moveStart()) : 0;

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(CyclotronRepairPoints.yaw(facing)));
        pose.translate(-0.5 - block.kind().masterPart(), -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (String name : shown) {
                int part = model.part(name);
                if (part >= 0) PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, name.startsWith("module") ? slide : 0, null, 0, 0, quadLight);
            }
        }
        Labels.draw(block.model(), "static", pose.last(), buffers, light);
        for (String name : shown) {
            Labels.draw(block.model(), name, pose.last(), buffers, light, 0, 0, name.startsWith("module") ? slide : 0);
        }
        pose.popPose();
    }
}
