package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.QpuMountBE;
import dev.mirny.zarya.block.QpuMountBlock;
import dev.mirny.zarya.block.QpuSwap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class QpuMountRenderer implements BlockEntityRenderer<QpuMountBE> {
    static final String MODEL = "qpu_mount";
    static final double DETAIL_RANGE = 40;
    static final float QPU_OUT = 8;
    static final float CLAMP_OPEN = 0.45F;
    static final float MOVE_TICKS = 40;
    static final int RED = 0xFFFF3A30;
    static final int GREEN = 0xFF38F060;
    static final int WHITE = 0xFFFFFFFF;
    static final int BLOOM_RED = 0xFF9A2018;
    static final int BLOOM_GREEN = 0xFF1E9A38;
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final int LIGHT_QUADS = 8;

    private static final String[] CLAMPS = {"clamp_left_front", "clamp_left_rear", "clamp_right_front", "clamp_right_rear"};
    private static final float[] CLAMP_SIDE = {1, 1, -1, -1};

    private final int[] colours = new int[QpuSwap.BUTTONS];
    private PanelModel cached;
    private int partStatic, partKeys, partQpu, partLights;
    private final int[] partClamps = new int[CLAMPS.length];
    private int lightsTexture;
    private float[][] buttonQuads;

    public QpuMountRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(QpuMountBE be) {
        return new AABB(be.getBlockPos()).inflate(1.6);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }

    private void bind(PanelModel model) {
        if (cached == model) return;
        cached = model;
        partStatic = model.part("static");
        partKeys = model.part("keys");
        partQpu = model.part("qpu");
        partLights = model.part("lights");
        for (int i = 0; i < CLAMPS.length; i++) partClamps[i] = model.part(CLAMPS[i]);
        lightsTexture = -1;
        for (int t = 0; t < model.textures.length; t++) if (model.textureNames[t].equals("key_lights")) lightsTexture = t;
        buttonQuads = null;
        if (partLights >= 0 && lightsTexture >= 0) {
            float[] all = model.parts[partLights][lightsTexture];
            buttonQuads = new float[QpuSwap.BUTTONS][];
            for (int b = 0; b < QpuSwap.BUTTONS; b++) {
                int from = b * LIGHT_QUADS * PanelModel.QUAD;
                if (from + LIGHT_QUADS * PanelModel.QUAD <= all.length) {
                    buttonQuads[b] = java.util.Arrays.copyOfRange(all, from, from + LIGHT_QUADS * PanelModel.QUAD);
                }
            }
        }
    }

    static float eased(QpuMountBE be, double time) {
        boolean out = QpuMountBE.out(be.swap().phase());
        float t = (float) Math.max(0, Math.min(1, (time - be.moveStart()) / MOVE_TICKS));
        t = t * t * (3 - 2 * t);
        return out ? t : 1 - t;
    }

    @Override
    public void render(QpuMountBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        bind(model);
        Direction facing = be.getBlockState().getValue(QpuMountBlock.FACING);
        int packed = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));
        int light = LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));

        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        boolean near = camera.distanceToSqr(Vec3.atCenterOf(be.getBlockPos())) < DETAIL_RANGE * DETAIL_RANGE;
        QpuSwap swap = be.swap();
        float open = eased(be, AnimClock.ticks(level.getGameTime(), partialTick));
        float qpuZ = -QPU_OUT * Math.max(0, Math.min(1, (open - 0.5F) * 2));
        float clamp = CLAMP_OPEN * Math.min(1, open * 2);
        boolean showQpu = swap.phase() != QpuSwap.Phase.EMPTY;

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        PoseStack.Pose last = pose.last();

        for (int t = 0; t < model.textures.length; t++) {
            if (t == lightsTexture) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            PanelRenderer.write(vc, last, model.parts[partStatic][t], 0, 0, 0, null, 0, 0, quadLight);
            if (near) PanelRenderer.write(vc, last, model.parts[partKeys][t], 0, 0, 0, null, 0, 0, quadLight);
            if (showQpu) PanelRenderer.write(vc, last, model.parts[partQpu][t], 0, 0, qpuZ, null, 0, 0, quadLight);
            for (int c = 0; c < CLAMPS.length; c++) {
                PanelRenderer.write(vc, last, model.parts[partClamps[c]][t], CLAMP_SIDE[c] * clamp, 0, 0, null, 0, 0, quadLight);
            }
        }

        if (near && lightsTexture >= 0 && partLights >= 0) {
            boolean red = swap.phase() == QpuSwap.Phase.RED;
            boolean green = swap.phase() == QpuSwap.Phase.GREEN;
            java.util.Arrays.fill(colours, WHITE);
            if (red || green) {
                int lit = red ? RED : GREEN;
                for (int b = 0; b < QpuSwap.BUTTONS; b++) if (swap.isLit(b)) colours[b] = lit;
            }
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[lightsTexture]));
            writeLights(vc, last, model.parts[partLights][lightsTexture], colours);
            if (buttonQuads != null && (red || green)) {
                int bloom = red ? BLOOM_RED : BLOOM_GREEN;
                for (int b = 0; b < QpuSwap.BUTTONS; b++) {
                    if (swap.isLit(b) && buttonQuads[b] != null) Glow.submit(last.pose(), buttonQuads[b], bloom);
                }
            }
        }
        pose.popPose();
    }

    private static void writeLights(VertexConsumer vc, PoseStack.Pose pose, float[] data, int[] colours) {
        int perButton = LIGHT_QUADS * PanelModel.QUAD;
        for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
            int argb = colours[Math.min(colours.length - 1, q / perButton)];
            float nx = data[q + 20];
            float ny = data[q + 21];
            float nz = data[q + 22];
            for (int v = 0; v < 4; v++) {
                int i = q + v * 5;
                vc.addVertex(pose, data[i], data[i + 1], data[i + 2])
                        .setColor(argb)
                        .setUv(data[i + 3], data[i + 4])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose, nx, ny, nz);
            }
        }
    }
}
