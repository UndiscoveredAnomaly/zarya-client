package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.StartupTimeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.CblEmitterBE;
import dev.mirny.zarya.block.CblEmitterBlock;
import dev.mirny.zarya.block.GridFootprint;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.util.Map;
import java.util.WeakHashMap;

public class CblEmitterRenderer implements BlockEntityRenderer<CblEmitterBE> {
    private static final ResourceLocation BEAM = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/panel/cbl_emitter/beam.png");
    private static final float[] WHITE = {1F, 1F, 1F};
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float BLOOM_CORE = 0.7F;
    private static final float BLOOM_LAMPS = 0.5F;
    private static final float BLOOM_RINGS = 0.5F;
    private static final float SOUND_VOLUME = 3F;
    private static final Map<CblEmitterBE, CblBeamAnim> ANIMS = new WeakHashMap<>();

    public CblEmitterRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(CblEmitterBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CblEmitterBE be) {
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof CblEmitterBlock block)) return new AABB(be.getBlockPos());
        Direction facing = state.getValue(CblEmitterBlock.FACING);
        double[] b = CblBeam.bounds(facing.getStepX(), facing.getStepZ(), block.above(), CblSettings.scale());
        return new AABB(b[0], b[1], b[2], b[3], b[4], b[5]).move(be.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(CblEmitterBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(be))) return;
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof CblEmitterBlock block)) return;
        boolean above = block.above();
        PanelModel model = PanelModel.get(above ? "cbl_emitter_u" : "cbl_emitter_d");
        if (model == null) return;
        Direction facing = state.getValue(CblEmitterBlock.FACING);
        GridFootprint fp = block.footprint();
        CblLook look = CblLook.now(block.index());
        double time = AnimClock.seconds(level.getGameTime(), partialTick);
        float flicker = look.flicker(time);
        float[] halo = look.halo();
        float bloom = CblSettings.bloom() * (float) StartupTimeline.bloom(ClientState.startupAge());
        int light = light(level, be.getBlockPos(), facing, above);

        int parts = model.partNames.length;
        boolean[] show = new boolean[parts];
        boolean[] glowing = new boolean[parts];
        int[] tint = new int[parts];
        java.util.Arrays.fill(tint, 0xFFFFFFFF);
        show[0] = true;
        int lamp = CblLook.argb(look.lampColour(), 1F);
        for (int k = 0; k < CblLook.COLLARS; k++) {
            int off = model.part("lamp_off_" + k);
            int lit = model.part("lamp_lit_" + k);
            boolean on = look.lampsLit(k, time);
            if (off >= 0) show[off] = !on;
            if (lit >= 0 && on) {
                show[lit] = true;
                glowing[lit] = true;
                tint[lit] = lamp;
            }
        }

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-(fp.anchorI + 0.5), -(fp.anchorJ + 0.5), -(fp.anchorK + 0.5));
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < parts; p++) {
                if (!show[p]) continue;
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight, tint[p]);
            }
        }

        if (bloom > 0.001F) {
            int glow = CblLook.argb(blend(look.lampColour(), WHITE, 0.2F), BLOOM_LAMPS * bloom);
            for (int p = 0; p < parts; p++) {
                if (!glowing[p]) continue;
                for (int t = 0; t < model.textures.length; t++) Glow.submit(pose.last().pose(), model.parts[p][t], glow);
            }
        }

        CblBeamAnim anim = anim(be, look, time);
        if (anim.visible() || anim.ringsShowing(time)) drawBeam(pose, buffers, above, anim, halo, flicker, bloom, time);
        pose.popPose();
    }

    static void tick(CblEmitterBE be) {
        Level level = be.getLevel();
        if (level == null || !(be.getBlockState().getBlock() instanceof CblEmitterBlock block)) return;
        CblBeamAnim anim = anim(be, CblLook.now(block.index()), AnimClock.seconds(level.getGameTime(), 0F));
        if (anim.takeChange() == 0) return;
        BlockPos at = be.getBlockPos();
        level.playLocalSound(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, ModSounds.CBL_SHOCKWAVE.get(), SoundSource.BLOCKS,
                SOUND_VOLUME, 1F, false);
    }

    private static CblBeamAnim anim(CblEmitterBE be, CblLook look, double time) {
        CblBeamAnim anim = ANIMS.computeIfAbsent(be, b -> new CblBeamAnim());
        anim.update(look.live() && look.beam() > 0.001F, look.beam(), time);
        return anim;
    }

    private static void drawBeam(PoseStack pose, MultiBufferSource buffers, boolean above, CblBeamAnim anim, float[] halo, float flicker,
                                  float bloom, double time) {
        float scale = CblSettings.scale();
        float strength = anim.level() * flicker * (float) anim.fade();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(BEAM));
        float[][] colours = {halo, blend(halo, WHITE, 0.55F), WHITE};
        float[] coreQuads = null;
        for (int layer = 0; anim.visible() && layer < CblBeam.LAYERS.length; layer++) {
            double[] l = CblBeam.LAYERS[layer];
            float[] quads = CblBeam.ribbons(above, l[0] * scale, l[1] * scale, anim.tail(), anim.head());
            PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT,
                    CblLook.argb(colours[layer], 1F, (float) l[2] * Math.min(1F, strength)));
            if (layer == CblBeam.LAYERS.length - 1) coreQuads = quads;
        }
        if (bloom > 0.001F && coreQuads != null) {
            Glow.submit(pose.last().pose(), coreQuads, CblLook.argb(blend(halo, WHITE, 0.35F), strength * BLOOM_CORE * bloom));
        }
        for (int i = 0; i < CblBeamAnim.RINGS; i++) {
            double u = anim.ringProgress(i, time);
            if (u < 0) continue;
            double f = CblBeamAnim.ringAt(i);
            double radius = CblBeam.ringRadius(f, u) * scale;
            float alpha = (float) CblBeam.ringAlpha(u);
            float[] quads = CblBeam.ring(above, f, radius, CblBeam.RING_WIDTH * scale);
            float[] colour = blend(halo, WHITE, 0.5F);
            PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT,
                    CblLook.argb(colour, 1F, Math.min(1F, alpha * Math.max(0.5F, anim.level()))));
            if (bloom > 0.001F) Glow.submit(pose.last().pose(), quads, CblLook.argb(colour, alpha * BLOOM_RINGS * bloom));
        }
    }

    private static float[] blend(float[] a, float[] b, float t) {
        return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static int light(Level level, BlockPos anchor, Direction facing, boolean above) {
        BlockPos p = anchor.relative(facing).relative(above ? Direction.DOWN : Direction.UP);
        int packed = LevelRenderer.getLightColor(level, p);
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }
}
