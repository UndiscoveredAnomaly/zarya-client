package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.access.IdTier;
import dev.mirny.zarya.block.KeycardReaderBE;
import dev.mirny.zarya.block.LockerBE;
import dev.mirny.zarya.block.LockerBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class LockerRenderer implements BlockEntityRenderer<LockerBE> {
    static final float DOOR_OPEN = -105F;
    static final float OPEN_TICKS = 8F;
    static final float HINGE_X = 13.7F;
    static final float HINGE_Z = 2.1F;
    static final int LOCKED_RGB = 0xE02A20;
    static final int UNLOCKED_RGB = 0x30D050;
    static final int READING_RGB = 0xFFB020;
    static final float BLOOM = 0.75F;
    private static final float SLOT_X = 4.3F;
    private static final float SLOT_Y = 16.6F;
    private static final float CARD_OUT_Z = -2.0F;
    private static final float CARD_IN_Z = 1.95F;
    private static final float CARD_SCALE = 0.3F;

    public LockerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(LockerBE be) {
        return new AABB(be.getBlockPos()).inflate(1.0).expandTowards(0, 1.0, 0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    static float ease(float t) {
        return t * t * (3 - 2 * t);
    }

    static float insertion(float t, float out) {
        float slide = LockerBE.SLIDE_TICKS;
        if (t < 0 || t >= out + slide) return -1;
        if (t < slide) return t / slide;
        if (t < out) return 1;
        return 1 - (t - out) / slide;
    }

    @Override
    public void render(LockerBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null || !(be.getBlockState().getBlock() instanceof LockerBlock block)) return;
        PanelModel model = PanelModel.get(block.skin().id());
        if (model == null) return;
        int partStatic = model.part("static");
        int partDoor = model.part("door");
        int partLight = model.part("light");
        boolean open = be.getBlockState().getValue(LockerBlock.OPEN);
        boolean locked = be.getBlockState().getValue(LockerBlock.LOCKED);
        Direction facing = be.getBlockState().getValue(LockerBlock.FACING);
        double time = AnimClock.ticks(level.getGameTime(), partialTick);
        float target = open ? 1 : 0;
        if (be.animTime < 0) be.anim = target;
        else be.anim += Math.max(-1, Math.min(1, (target - be.anim) * 1000)) * (float) Math.min(1, (time - be.animTime) / OPEN_TICKS);
        be.animTime = time;
        be.anim = Math.max(0, Math.min(1, be.anim));
        float t = ease(be.anim);
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));
        boolean hack = be.cardTrim.equals(KeycardReaderBE.HACK_ANIMATION);
        float card = insertion((float) (time - be.cardStart), hack ? KeycardReaderBE.HACK_TICKS : LockerBE.READ_TICKS);

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, 0, -0.5);

        if (card >= 0 && block.skin().secure()) drawCard(be, pose, buffers, level, light, card);

        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        for (int tex = 0; tex < model.textures.length; tex++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
            PanelRenderer.write(vc, pose.last(), model.parts[partStatic][tex], 0, 0, 0, null, 0, 0, light);
        }

        pose.pushPose();
        pose.translate(HINGE_X, 0, HINGE_Z);
        pose.mulPose(Axis.YP.rotationDegrees(DOOR_OPEN * t));
        pose.translate(-HINGE_X, 0, -HINGE_Z);
        for (int tex = 0; tex < model.textures.length; tex++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
            PanelRenderer.write(vc, pose.last(), model.parts[partDoor][tex], 0, 0, 0, null, 0, 0, light);
        }
        if (block.skin().secure() && partLight >= 0) {
            int rgb = card >= 0 && card < 1.0F + LockerBE.READ_TICKS ? (be.pending() != LockerBE.Pending.NONE ? READING_RGB : stateRgb(locked)) : stateRgb(locked);
            int argb = 0xFF000000 | rgb;
            int bloom = (Math.round(BLOOM * 255) << 24) | rgb;
            for (int tex = 0; tex < model.textures.length; tex++) {
                float[] quads = model.parts[partLight][tex];
                if (quads.length == 0) continue;
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
                PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, argb);
                Glow.submit(pose.last().pose(), quads, bloom);
            }
        }
        pose.popPose();
        pose.popPose();
    }

    private static int stateRgb(boolean locked) {
        return locked ? LOCKED_RGB : UNLOCKED_RGB;
    }

    private static void drawCard(LockerBE be, PoseStack pose, MultiBufferSource buffers, Level level, int light, float f) {
        ItemStack stack;
        if (be.cardTrim.equals(KeycardReaderBE.HACK_ANIMATION)) {
            stack = new ItemStack(ZaryaMod.DOORJACK.get());
        } else {
            stack = new ItemStack(ZaryaMod.idCard(IdTier.ofTrim(be.cardTrim)));
            stack.set(ZaryaMod.ID_CARD_DATA.get(), new IdCardData("", "", be.cardTrim, List.of()));
        }
        float z = CARD_OUT_Z + (CARD_IN_Z - CARD_OUT_Z) * f;
        pose.pushPose();
        pose.translate(SLOT_X / 16F, SLOT_Y / 16F, z / 16F);
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.scale(CARD_SCALE, CARD_SCALE, CARD_SCALE);
        pose.translate(0, -0.5, -0.5);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, level, 0);
        pose.popPose();
    }
}
