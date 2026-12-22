package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.SynthBE;
import dev.mirny.zarya.block.SynthBlock;
import dev.mirny.zarya.common.SynthNet;
import dev.mirny.zarya.common.SynthView;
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
import org.joml.Quaternionf;

public class SynthRenderer implements BlockEntityRenderer<SynthBE> {
    static final String MODEL = "synth";
    static final int GREEN = 0xFF46FF8A;
    static final int BLUE = 0xFF4FB2FF;
    static final int HELD = 0xFFBFE8FF;
    static final int FROZEN_RED = 0xFF9A2A20;
    static final int AMBER = 0xFFFFB347;
    static final int RED = 0xFFFF3B30;
    static final int IDLE_RING = 0xFFB8C8D8;
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float HINGE_R = 19.5F;
    private static final float HINGE_Y = 25.6F;
    private static final float LOWER_DROP = 22.5F;
    private static final float UPPER_TELESCOPE = 17.5F;
    private static final float UPPER_DROP = 40F;
    private static final float[] TREAD_TOP = new float[6];

    static {
        for (int i = 0; i < 6; i++) TREAD_TOP[i] = 26F - i * 26F / 6F;
    }

    private PanelModel cached;
    private int pStatic, pGlass, pDoorLo, pDoorUp, pGlassLo, pGlassUp, pRing, pRingGlow, pQcc, pCore, pCells, pGrid, pSheet;
    private final int[] pFlaps = new int[8];
    private final int[] pTreads = new int[6];
    private final int[] pFrames = new int[SynthView.LAYERS];
    private int casing = -1;
    private int white = -1;
    private int ringIn = -1;
    private float[][] cells;

    public SynthRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(SynthBE be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 4, p.getY() - 1, p.getZ() - 4, p.getX() + 5, p.getY() + 6, p.getZ() + 5);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    private void bind(PanelModel m) {
        if (cached == m) return;
        cached = m;
        pStatic = m.part("static");
        pGlass = m.part("glass");
        pDoorLo = m.part("door_lo");
        pDoorUp = m.part("door_up");
        pGlassLo = m.part("glass_door_lo");
        pGlassUp = m.part("glass_door_up");
        pRing = m.part("ring");
        pRingGlow = m.part("ring_glow");
        pQcc = m.part("qcc");
        pCore = m.part("core");
        pCells = m.part("cells");
        pGrid = m.part("grid");
        pSheet = m.part("sheet");
        for (int i = 0; i < 8; i++) pFlaps[i] = m.part("flap_" + i);
        for (int i = 0; i < 6; i++) pTreads[i] = m.part("tread_" + i);
        for (int i = 0; i < SynthView.LAYERS; i++) pFrames[i] = m.part("frame_" + i);
        for (int t = 0; t < m.textures.length; t++) {
            if (m.textureNames[t].equals("casing")) casing = t;
            if (m.textureNames[t].equals("white")) white = t;
            if (m.textureNames[t].equals("ring_in")) ringIn = t;
        }
        cells = new float[SynthNet.CELLS][];
        if (pCells >= 0 && casing >= 0) {
            float[] all = m.parts[pCells][casing];
            for (int i = 0; i < SynthNet.CELLS && (i + 1) * PanelModel.QUAD <= all.length; i++) {
                cells[i] = java.util.Arrays.copyOfRange(all, i * PanelModel.QUAD, (i + 1) * PanelModel.QUAD);
            }
        }
    }

    static float angle(Direction facing) {
        return 180F - facing.toYRot();
    }

    @Override
    public void render(SynthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        bind(model);
        SynthView v = SynthState.get();
        float time = AnimClock.screenSeconds(level.getGameTime(), partialTick);
        int packed = LevelRenderer.getLightColor(level, be.getBlockPos().above(2));
        int light = LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle(be.getBlockState().getValue(SynthBlock.FACING))));
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        float doorway = (float) Math.max(0, Math.min(1, SynthState.door() * 2 - 1));
        float tele = Math.min(1, doorway / 0.45F);
        float sink = Math.max(0, (doorway - 0.45F) / 0.55F);
        float lowerDy = -LOWER_DROP * sink;
        float upperDy = -UPPER_TELESCOPE * smooth(tele) - (UPPER_DROP - UPPER_TELESCOPE) * sink;
        float stairs = (float) Math.max(0, Math.min(1, SynthState.door() * 2));
        float ringDy = (float) (SynthState.ringY() - SynthView.PARK_Y);
        float flaps = (float) SynthState.flaps();
        boolean showQpu = v.qpu();

        for (int t = 0; t < model.textures.length; t++) {
            if (t == white) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int ql = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            draw(vc, pose, model, pStatic, t, 0, ql);
            draw(vc, pose, model, pDoorLo, t, lowerDy, ql);
            draw(vc, pose, model, pDoorUp, t, upperDy, ql);
            for (int i = 0; i < 6; i++) {
                float p = Math.max(0, Math.min(1, stairs * 1.6F - (5 - i) * 0.12F));
                if (p <= 0) continue;
                draw(vc, pose, model, pTreads[i], t, -(TREAD_TOP[i] + 1.2F) * (1 - smooth(p)), ql);
            }
            if (t != ringIn) draw(vc, pose, model, pRing, t, ringDy, ql);
            if (v.qcc() && !showQpu) qcc(vc, pose, model, t, ql);
            for (int k = 0; k < 8; k++) flap(vc, pose, model, k, t, flaps, ql);
            if (pCore >= 0 && model.parts[pCore][t].length > 0) {
                PanelRenderer.write(vc, pose.last(), model.parts[pCore][t], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, coreColour(v));
            }
        }

        ringGlow(buffers, pose, model, v, ringDy, time);
        if (!showQpu && v.stage() >= SynthView.SYNTH) printed(buffers, pose, model, v, light, time);
        if (showQpu) realQpu(buffers, pose, v, light);
        glass(buffers, pose, model, lowerDy, upperDy, light);
        pose.popPose();
    }

    private static void draw(VertexConsumer vc, PoseStack pose, PanelModel m, int part, int t, float dy, int light) {
        if (part < 0) return;
        float[] data = m.parts[part][t];
        if (data.length == 0) return;
        PanelRenderer.write(vc, pose.last(), data, 0, dy, 0, null, 0, 0, light);
    }

    private void qcc(VertexConsumer vc, PoseStack pose, PanelModel m, int t, int light) {
        if (pQcc < 0 || m.parts[pQcc][t].length == 0) return;
        float tilt = (float) SynthState.tilt();
        pose.pushPose();
        pose.translate(0, SynthView.CHIP_Y - 0.2F, 0);
        pose.mulPose(Axis.XP.rotationDegrees(-90F * smooth(tilt)));
        pose.translate(0, -(SynthView.CHIP_Y - 0.2F), 0);
        PanelRenderer.write(vc, pose.last(), m.parts[pQcc][t], 0, 0, 0, null, 0, 0, light);
        pose.popPose();
    }

    private void flap(VertexConsumer vc, PoseStack pose, PanelModel m, int k, int t, float open, int light) {
        int part = pFlaps[k];
        if (part < 0 || m.parts[part][t].length == 0) return;
        double th = Math.toRadians(45 * k);
        float sx = (float) Math.sin(th), sz = (float) Math.cos(th);
        pose.pushPose();
        pose.translate(HINGE_R * sx, HINGE_Y, HINGE_R * sz);
        pose.mulPose(new Quaternionf().rotationAxis((float) Math.toRadians(90 * smooth(open)), sz, 0, -sx));
        pose.translate(-HINGE_R * sx, -HINGE_Y, -HINGE_R * sz);
        PanelRenderer.write(vc, pose.last(), m.parts[part][t], 0, 0, 0, null, 0, 0, light);
        pose.popPose();
    }

    private void ringGlow(MultiBufferSource buffers, PoseStack pose, PanelModel m, SynthView v, float dy, float time) {
        if (pRingGlow < 0 || ringIn < 0) return;
        float[] data = m.parts[pRingGlow][ringIn];
        if (data.length == 0) return;
        int mode = v.powered() ? v.ringMode() : 0;
        int colour = switch (mode) {
            case 1 -> GREEN;
            case 2 -> BLUE;
            case 3 -> AMBER;
            default -> IDLE_RING;
        };
        if ((mode == 1 || mode == 2) && v.overheat()) colour = pulse(RED, time, 4);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(m.textures[ringIn]));
        PanelRenderer.write(vc, pose.last(), data, 0, dy, 0, null, 0, 0, LightTexture.FULL_BRIGHT, colour);
        if (mode != 0) {
            pose.pushPose();
            pose.translate(0, dy, 0);
            Glow.submit(pose.last().pose(), data, dim(colour, 0.6F));
            pose.popPose();
        }
    }

    private void printed(MultiBufferSource buffers, PoseStack pose, PanelModel m, SynthView v, int light, float time) {
        if (casing < 0) return;
        boolean annealing = v.stage() == SynthView.ANNEAL || v.stage() == SynthView.OUTRO;
        float heat = annealing ? (float) Math.max(0, Math.min(1, v.temp())) : 0;
        int baseColour = annealing ? lerp(0xFFFFFFFF, AMBER, heat) : 0xFFFFFFFF;
        int baseLight = annealing && heat > 0.3F ? LightTexture.FULL_BRIGHT : light;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(m.textures[casing]));
        int locked = v.stage() == SynthView.SYNTH ? v.layers() : SynthView.LAYERS;
        for (int k = 0; k < SynthView.LAYERS; k++) {
            int part = pFrames[k];
            if (part < 0) continue;
            float[] data = m.parts[part][casing];
            if (k < locked) {
                PanelRenderer.write(vc, pose.last(), data, 0, 0, 0, null, 0, 0, baseLight, baseColour);
            } else if (k == locked && v.stage() == SynthView.SYNTH) {
                int ghost = pulse(GREEN, time, 1.5F);
                PanelRenderer.write(vc, pose.last(), data, 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, ghost);
                Glow.submit(pose.last().pose(), data, dim(GREEN, 0.35F));
            }
        }
        if (v.stage() < SynthView.LATTICE || cells == null) return;
        for (int i = 0; i < SynthNet.CELLS; i++) {
            if (cells[i] == null || !SynthNet.has(v.filled(), i)) continue;
            if (SynthNet.has(v.red(), i)) {
                boolean held = v.pulse() > 0;
                int c = held ? FROZEN_RED : pulse(RED, time, 3);
                PanelRenderer.write(vc, pose.last(), cells[i], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, c);
                Glow.submit(pose.last().pose(), cells[i], dim(RED, held ? 0.25F : 0.5F));
            } else {
                PanelRenderer.write(vc, pose.last(), cells[i], 0, 0, 0, null, 0, 0, baseLight, baseColour);
            }
        }
        if (annealing && heat > 0.2F) {
            for (int k = 0; k < SynthView.LAYERS; k++) {
                if (pFrames[k] >= 0) Glow.submit(pose.last().pose(), m.parts[pFrames[k]][casing], dim(AMBER, heat * 0.45F));
            }
        }
        if (v.stage() == SynthView.LATTICE && white >= 0) {
            VertexConsumer lines = buffers.getBuffer(RenderType.entityCutoutNoCull(m.textures[white]));
            boolean held = v.pulse() > 0;
            int grid = held ? HELD : pulse(BLUE, time, 0.7F);
            if (pGrid >= 0) {
                PanelRenderer.write(lines, pose.last(), m.parts[pGrid][white], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, grid);
                Glow.submit(pose.last().pose(), m.parts[pGrid][white], held ? dim(HELD, 0.9F) : dim(BLUE, 0.4F));
            }
            if (pSheet >= 0) {
                float y = (float) SynthState.ringY();
                PanelRenderer.write(lines, pose.last(), m.parts[pSheet][white], 0, y, 0, null, 0, 0, LightTexture.FULL_BRIGHT, BLUE);
                pose.pushPose();
                pose.translate(0, y, 0);
                Glow.submit(pose.last().pose(), m.parts[pSheet][white], dim(BLUE, 0.7F));
                pose.popPose();
            }
        }
    }

    private void realQpu(MultiBufferSource buffers, PoseStack pose, SynthView v, int light) {
        PanelModel qpu = PanelModel.get(QpuMountRenderer.MODEL);
        if (qpu == null) return;
        int part = qpu.part("qpu");
        if (part < 0) return;
        float heat = v.stage() == SynthView.OUTRO ? (float) Math.max(0, Math.min(1, v.temp())) : 0;
        int colour = lerp(0xFFFFFFFF, AMBER, heat);
        pose.pushPose();
        pose.translate(-8, SynthView.CHIP_Y - 8, -7);
        for (int t = 0; t < qpu.textures.length; t++) {
            float[] data = qpu.parts[part][t];
            if (data.length == 0) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(qpu.textures[t]));
            PanelRenderer.write(vc, pose.last(), data, 0, 0, 0, null, 0, 0, qpu.emissive[t] ? LightTexture.FULL_BRIGHT : light, colour);
        }
        pose.popPose();
    }

    private void glass(MultiBufferSource buffers, PoseStack pose, PanelModel m, float lowerDy, float upperDy, int light) {
        for (int t = 0; t < m.textures.length; t++) {
            if (!m.textureNames[t].equals("glass")) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(m.textures[t]));
            draw(vc, pose, m, pGlass, t, 0, light);
            draw(vc, pose, m, pGlassLo, t, lowerDy, light);
            draw(vc, pose, m, pGlassUp, t, upperDy, light);
        }
    }

    private static int coreColour(SynthView v) {
        if (!v.powered()) return 0xFF1A1208;
        if (v.stage() == SynthView.ANNEAL && !v.vented()) return lerp(0xFF5A3410, AMBER, (float) Math.max(0, Math.min(1, v.temp())));
        if (v.qcc() || v.qpu()) return 0xFFB07A30;
        return 0xFF5A3A18;
    }

    static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    static int pulse(int argb, float time, float hz) {
        float k = 0.7F + 0.3F * (float) Math.sin(time * hz * 2 * Math.PI);
        return dim(argb, k);
    }

    static int dim(int argb, float k) {
        int r = (int) (((argb >> 16) & 255) * k);
        int g = (int) (((argb >> 8) & 255) * k);
        int b = (int) ((argb & 255) * k);
        return 0xFF000000 | Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, b);
    }

    static int lerp(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
