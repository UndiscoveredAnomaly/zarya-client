package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.HologramBE;
import dev.mirny.zarya.block.HologramBlock;
import dev.mirny.zarya.block.HologramLook;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

public final class HologramRenderer implements BlockEntityRenderer<HologramBE> {
    private static final int CAUTION = 0xFFAA18;
    private static final int DANGER = 0xFF2820;
    private static final float STRIP = 0.8F;
    private static final float BAND = 0.45F;
    private static final float FILM = 0.12F;
    private static final float[] XYZ;
    private static final int[] CAUTION_ARGB;
    private static final int[] DANGER_ARGB;

    static {
        List<float[]> quads = new ArrayList<>();
        List<Float> strengths = new ArrayList<>();
        for (float z : new float[]{0.95F, 2.05F}) {
            add(quads, strengths, -13, 12, 29, 14, z, BAND);
            add(quads, strengths, -13, 2, 29, 4, z, BAND);
            add(quads, strengths, -13, 4, 29, 12, z, FILM);
        }
        for (float z : new float[]{-0.04F, 3.04F}) {
            add(quads, strengths, 30, 4, 31, 12, z, STRIP);
            add(quads, strengths, -15, 4, -14, 12, z, STRIP);
        }
        XYZ = new float[quads.size() * 12];
        CAUTION_ARGB = new int[quads.size() * 4];
        DANGER_ARGB = new int[quads.size() * 4];
        for (int q = 0; q < quads.size(); q++) {
            for (int i = 0; i < 12; i++) XYZ[q * 12 + i] = quads.get(q)[i] / 16F;
            int alpha = Math.round(strengths.get(q) * 255) << 24;
            for (int v = 0; v < 4; v++) {
                CAUTION_ARGB[q * 4 + v] = alpha | CAUTION;
                DANGER_ARGB[q * 4 + v] = alpha | DANGER;
            }
        }
    }

    public HologramRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static void add(List<float[]> quads, List<Float> strengths, float x0, float y0, float x1, float y1, float z, float strength) {
        quads.add(new float[]{x1, y0, z, x0, y0, z, x0, y1, z, x1, y1, z});
        strengths.add(strength);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(HologramBE be) {
        return new AABB(be.getBlockPos()).inflate(1, 0, 1);
    }

    @Override
    public void render(HologramBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        HologramLook look = be.getBlockState().getValue(HologramBlock.LOOK);
        if (look == HologramLook.OFF) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - be.getBlockState().getValue(HologramBlock.FACING).toYRot()));
        pose.translate(-0.5, 0, -0.5);
        Glow.submit(pose.last().pose(), XYZ, look == HologramLook.DANGER ? DANGER_ARGB : CAUTION_ARGB, XYZ.length / 3);
        pose.popPose();
    }
}
