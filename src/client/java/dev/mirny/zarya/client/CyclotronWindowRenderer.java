package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.CyclotronRepairPoints;
import dev.mirny.zarya.block.CyclotronWindowBE;
import dev.mirny.zarya.block.CyclotronWindowBlock;
import dev.mirny.zarya.common.CyclotronStates;
import dev.mirny.zarya.common.CyclotronView;
import java.util.Map;
import java.util.WeakHashMap;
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

public class CyclotronWindowRenderer implements BlockEntityRenderer<CyclotronWindowBE> {
    private static final Map<CyclotronWindowBE, CyclotronBeamFade> FADES = new WeakHashMap<>();
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float BLOOM_CORE = 0.6F;
    private static final float BLOOM_HALO = 0.3F;
    private static final float HALO_ALPHA = 0.5F;

    public CyclotronWindowRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CyclotronWindowBE be) {
        return new AABB(be.getBlockPos()).inflate(2);
    }

    private static int light(Level level, BlockPos pos) {
        int packed = LevelRenderer.getLightColor(level, pos);
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    @Override
    public void render(CyclotronWindowBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(CyclotronWindowBlock.MODEL);
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(CyclotronWindowBlock.FACING);
        int light = light(level, be.getBlockPos());
        double seconds = AnimClock.seconds(level.getGameTime(), partialTick);
        CyclotronView view = CyclotronState.get();
        CyclotronBeamLook.Beam beam = FADES.computeIfAbsent(be, k -> new CyclotronBeamFade())
                .step(CyclotronBeamLook.of(view, seconds), view.state() == CyclotronStates.BROKEN, seconds);
        int casing = model.part("casing");
        int glass = model.part("glass");
        int core = model.part("core");
        int halo = model.part("halo");

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(CyclotronRepairPoints.yaw(facing)));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        PoseStack.Pose base = pose.last();

        for (int t = 0; t < model.textures.length; t++) {
            if (casing >= 0) {
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                PanelRenderer.write(vc, base, model.parts[casing][t], 0, 0, 0, null, 0, 0, light);
            }
            if (beam.lit()) {
                int tint = argb(beam.rgb(), 1F, Math.min(1F, beam.level()));
                if (core >= 0) {
                    VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                    PanelRenderer.write(vc, base, model.parts[core][t], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, tint);
                    Glow.submit(base.pose(), model.parts[core][t], argb(beam.rgb(), BLOOM_CORE * beam.level(), 1F));
                }
                if (halo >= 0) {
                    VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(model.textures[t]));
                    PanelRenderer.write(vc, base, model.parts[halo][t], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT,
                            argb(beam.rgb(), HALO_ALPHA * Math.min(1F, beam.level()), 1F));
                    Glow.submit(base.pose(), model.parts[halo][t], argb(beam.rgb(), BLOOM_HALO * beam.level(), 1F));
                }
            }
            if (glass >= 0) {
                VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(model.textures[t]));
                PanelRenderer.write(vc, base, model.parts[glass][t], 0, 0, 0, null, 0, 0, light);
            }
        }
        pose.popPose();
    }

    private static int argb(int rgb, float alpha, float scale) {
        int a = Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        int r = Math.round(Math.min(255, ((rgb >> 16) & 0xFF) * scale));
        int g = Math.round(Math.min(255, ((rgb >> 8) & 0xFF) * scale));
        int b = Math.round(Math.min(255, (rgb & 0xFF) * scale));
        return a << 24 | r << 16 | g << 8 | b;
    }
}
