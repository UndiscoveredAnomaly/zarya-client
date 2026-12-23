package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.CoolantReservoirBE;
import dev.mirny.zarya.block.CoolantReservoirBlock;
import dev.mirny.zarya.block.UnderfloorCoolantReservoirBlock;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class CoolantReservoirRenderer implements BlockEntityRenderer<CoolantReservoirBE> {
    private static final int COOLANT = 0xD02FDCFF;
    private static final int COOLANT_TOP = 0xFF8AF6FF;

    private static final float COOLANT_GLOW = 0.5F;

    public CoolantReservoirRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(CoolantReservoirBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CoolantReservoirBE be) {
        return new AABB(be.getBlockPos()).inflate(1).expandTowards(0, CoolantReservoirBlock.HEIGHT + 2, 0);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(CoolantReservoirBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                       int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(be))) return;
        Snapshot s = ClientState.get();
        float level = Math.max(0F, Math.min(1F, (float) (s.reservoir() / 100.0)));
        if (level <= 0.001F) return;

        float base = be.getBlockState().getBlock() instanceof UnderfloorCoolantReservoirBlock ? 2.0F : 0.0F;
        pose.pushPose();
        pose.translate(0.5, base, 0.5);
        Matrix4f m = pose.last().pose();

        float top = CoolantReservoirBlock.HEIGHT * level;
        float[] quads = fluidQuads(-0.5F, 0F, -0.5F, 0.5F, top, 0.5F);
        VertexConsumer fluid = buffers.getBuffer(ZaryaRenderTypes.coreFade());
        for (int q = 0; q < quads.length; q += 20) {
            int colour = q == quads.length - 20 ? COOLANT_TOP : COOLANT;
            for (int v = 0; v < 4; v++) {
                int i = q + v * 5;
                fluid.addVertex(m, quads[i], quads[i + 1], quads[i + 2])
                        .setColor(colour)
                        .setUv(0.5F, 0.5F)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT);
            }
        }

        int vertices = quads.length / 5;
        Glow.submit(m, glowXyz(quads), glowColours(vertices), vertices);

        pose.popPose();
    }

    private static float[] glowXyz(float[] quads) {
        float[] xyz = new float[quads.length / 5 * 3];
        for (int v = 0, q = 0; q < quads.length; v++, q += 5) {
            xyz[v * 3] = quads[q];
            xyz[v * 3 + 1] = quads[q + 1];
            xyz[v * 3 + 2] = quads[q + 2];
        }
        return xyz;
    }

    private static int[] glowColours(int vertices) {
        int[] argb = new int[vertices];
        java.util.Arrays.fill(argb, COOLANT_TOP);
        for (int v = 0; v < vertices; v++) argb[v] = GlowEmitters.scale(argb[v], COOLANT_GLOW);
        return argb;
    }

    private static float[] fluidQuads(float x0, float y0, float z0, float x1, float y1, float z1) {
        return new float[]{

                x0, y0, z0, .5F, .5F, x1, y0, z0, .5F, .5F, x1, y1, z0, .5F, .5F, x0, y1, z0, .5F, .5F,

                x0, y0, z1, .5F, .5F, x0, y1, z1, .5F, .5F, x1, y1, z1, .5F, .5F, x1, y0, z1, .5F, .5F,

                x0, y0, z1, .5F, .5F, x0, y1, z1, .5F, .5F, x0, y1, z0, .5F, .5F, x0, y0, z0, .5F, .5F,

                x1, y0, z0, .5F, .5F, x1, y1, z0, .5F, .5F, x1, y1, z1, .5F, .5F, x1, y0, z1, .5F, .5F,

                x0, y1, z0, .5F, .5F, x1, y1, z0, .5F, .5F, x1, y1, z1, .5F, .5F, x0, y1, z1, .5F, .5F
        };
    }
}
