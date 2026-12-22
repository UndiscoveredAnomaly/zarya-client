package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.SwitchgearBE;
import dev.mirny.zarya.block.SwitchgearBlock;
import dev.mirny.zarya.common.Grid;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SwitchgearRenderer implements BlockEntityRenderer<SwitchgearBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float BLOOM_LENS = 0.55F;

    public SwitchgearRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(SwitchgearBE be) {
        return new AABB(be.getBlockPos()).inflate(3);
    }

    @Override
    public void render(SwitchgearBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof SwitchgearBlock block)) return;
        PanelModel model = PanelModel.get(block.kind().model());
        if (model == null) return;
        Direction facing = state.getValue(SwitchgearBlock.FACING);
        Grid grid = block.kind().grid();
        Snapshot s = ClientState.get();
        SwitchgearMeta meta = SwitchgearMeta.get();

        double now = AnimClock.ticks(level.getGameTime(), partialTick);
        double ticks = be.lastFrame < 0 ? 0 : Math.max(0, Math.min(10, now - be.lastFrame));
        be.lastFrame = now;
        double seconds = now / 20.0;

        boolean connected = s.gridSelected() == grid;
        boolean up = s.gridUp(grid);
        boolean carrying = connected && up;
        be.leverShown = SwitchgearLook.stepLever(be.leverShown, connected, ticks);
        be.needleShown1 = SwitchgearLook.stepNeedle(be.needleShown1, SwitchgearLook.needleTarget(1, seconds, up), ticks);
        be.needleShown2 = SwitchgearLook.stepNeedle(be.needleShown2, SwitchgearLook.needleTarget(2, seconds, up), ticks);
        SwitchgearLook.Lamp lens = SwitchgearLook.lens(connected, carrying, up, seconds);
        boolean dialLit = SwitchgearLook.dialLit(connected, carrying);

        int light = light(level, be, facing);
        int lamps = textureNamed(model, "lamps");
        int[] part = {model.part("static"), model.part("lever"), model.part("needle_1"), model.part("needle_2"), model.part("lens"),
                model.part("dial_1"), model.part("dial_2")};

        float[] trip = meta.leverTrip();
        float[] reset = meta.leverReset();
        float leverY = SwitchgearLook.leverY(be.leverShown, trip[1], reset[1]);
        float leverAngle = SwitchgearLook.leverAngle(be.leverShown, trip[3], reset[3]);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int fixed = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            drawPart(vc, pose, model, part[0], t, fixed, 0F);
            if (part[1] >= 0) {
                pose.pushPose();
                pose.translate(trip[0], leverY, trip[2]);
                pose.mulPose(Axis.XP.rotationDegrees(leverAngle));
                drawPart(vc, pose, model, part[1], t, fixed, 0F);
                pose.popPose();
            }
            drawNeedle(vc, pose, model, part[2], t, fixed, meta.needle(1), be.needleShown1);
            drawNeedle(vc, pose, model, part[3], t, fixed, meta.needle(2), be.needleShown2);
            boolean lampTexture = t == lamps;
            if (part[4] >= 0) drawPart(vc, pose, model, part[4], t, lampTexture && !lens.lit() ? light : fixed, lampTexture ? lens.u() : 0F);
            float dialShift = dialLit ? 0.5F : 0F;
            int dialLight = lampTexture && !dialLit ? light : fixed;
            if (part[5] >= 0) drawPart(vc, pose, model, part[5], t, dialLight, lampTexture ? dialShift : 0F);
            if (part[6] >= 0) drawPart(vc, pose, model, part[6], t, dialLight, lampTexture ? dialShift : 0F);
        }

        if (lens.lit() && part[4] >= 0 && lamps >= 0) {
            int rgb = lens.yellow() ? 0xFFD628 : 0xFF2828;
            int argb = ((int) (BLOOM_LENS * 255) << 24) | rgb;
            Glow.submit(pose.last().pose(), model.parts[part[4]][lamps], argb);
        }
        pose.popPose();
    }

    private static void drawNeedle(VertexConsumer vc, PoseStack pose, PanelModel model, int part, int t, int light, float[] pivot, float angle) {
        if (part < 0) return;
        pose.pushPose();
        pose.translate(pivot[0], pivot[1], pivot[2]);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        drawPart(vc, pose, model, part, t, light, 0F);
        pose.popPose();
    }

    private static void drawPart(VertexConsumer vc, PoseStack pose, PanelModel model, int part, int t, int light, float du) {
        if (part < 0) return;
        PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, 0, null, du, 0, light);
    }

    private static int textureNamed(PanelModel model, String name) {
        for (int i = 0; i < model.textureNames.length; i++) if (model.textureNames[i].equals(name)) return i;
        return -1;
    }

    private static int light(Level level, SwitchgearBE be, Direction facing) {
        int packed = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }
}
