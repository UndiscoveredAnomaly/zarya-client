package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.MrsaBE;
import dev.mirny.zarya.block.MrsaBlock;
import dev.mirny.zarya.block.MrsaHatch;
import dev.mirny.zarya.block.MrsaShapes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.StartupTimeline;
import java.util.Map;
import java.util.WeakHashMap;

public class MrsaRenderer implements BlockEntityRenderer<MrsaBE> {
    private static final Map<MrsaBE, Double> lastStartup = new WeakHashMap<>();

    private static final String MODEL = "mrsa_array";
    private static final String[] STRIP_OFF = new String[MrsaStrips.COUNT];
    private static final String[] STRIP_LIT = new String[MrsaStrips.COUNT];

    static {
        for (int i = 0; i < MrsaStrips.COUNT; i++) {
            STRIP_OFF[i] = String.format("strip_off_%02d", i);
            STRIP_LIT[i] = String.format("strip_lit_%02d", i);
        }
    }

    private static final int MIN_BLOCK_LIGHT = 9;

    public MrsaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(MrsaBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(MrsaBE be) {
        return new AABB(be.getBlockPos()).inflate(Math.max(MrsaShapes.WIDTH, MrsaShapes.HEIGHT));
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    private static int light(Level level, BlockPos anchor, Direction facing) {

        int packed = LevelRenderer.getLightColor(level, anchor.relative(facing, 2));
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    static void tick(MrsaBE be) {
        Level level = be.getLevel();
        if (level == null || !(be.getBlockState().getBlock() instanceof MrsaBlock block)) return;
        double startupAge = ClientState.startupAge();
        Double before = lastStartup.put(be, startupAge);
        double at = StartupTimeline.mrsaAt(block.index());
        if (before != null && before >= 0 && before < at && startupAge >= at && startupAge - at < 2) {
            BlockPos p = be.getBlockPos();
            level.playLocalSound(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, ModSounds.BREAKER_COMPLETED.get(), SoundSource.BLOCKS, 2.0F, 0.6F, false);
        }
    }

    @Override
    public void render(MrsaBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(be))) return;
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(MrsaBlock.FACING);
        int light = light(level, be.getBlockPos(), facing);

        MrsaHatch.State hatch = be.hatch();
        int parts = model.partNames.length;
        int array = ((MrsaBlock) be.getBlockState().getBlock()).index();
        double startupAge = ClientState.startupAge();
        MrsaLook look = MrsaLook.forArray(MrsaLook.now(), ClientState.get(), array, startupAge);
        double stripAge = ClientState.purgeAge() >= 0 ? Double.NEGATIVE_INFINITY : ClientState.p4Clock();
        boolean[] show = new boolean[parts];
        boolean[] glowing = new boolean[parts];
        int[] tint = new int[parts];
        java.util.Arrays.fill(tint, 0xFFFFFFFF);
        show[0] = true;
        int argb = look.argb();
        for (int i = 0; i < MrsaStrips.COUNT; i++) {
            boolean on = look.lit() && MrsaStrips.on(array, i, stripAge);
            show(model, show, STRIP_OFF[i], !on);
            int lit = model.part(STRIP_LIT[i]);
            if (lit >= 0) {
                show[lit] = on;
                glowing[lit] = on;
                tint[lit] = argb;
            }
        }
        show(model, show, "hatch_panel", hatch == MrsaHatch.State.CLOSED);
        show(model, show, "capacitor_old", hatch == MrsaHatch.State.OPEN_OLD);
        show(model, show, "capacitor_new", hatch == MrsaHatch.State.OPEN_NEW);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-(MrsaShapes.ANCHOR_I + 0.5), -(MrsaShapes.ANCHOR_J + 0.5), -(MrsaShapes.ANCHOR_K + 0.5));
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < parts; p++) {
                if (!show[p]) continue;
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight, tint[p]);
            }
        }

        if (look.bloom() > 0.001F) {
            int bloom = look.bloomArgb();
            for (int p = 0; p < parts; p++) {
                if (!glowing[p]) continue;
                for (int t = 0; t < model.textures.length; t++) Glow.submit(pose.last().pose(), model.parts[p][t], bloom);
            }
        }
        pose.popPose();
    }

    private static void show(PanelModel model, boolean[] show, String part, boolean on) {
        int p = model.part(part);
        if (p >= 0) show[p] = on;
    }
}
