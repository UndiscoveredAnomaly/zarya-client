package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.ReaderOverride;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.block.KeycardReaderBE;
import dev.mirny.zarya.block.KeycardReaderBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class KeycardReaderRenderer implements BlockEntityRenderer<KeycardReaderBE> {
    private static final float SCALE = 0.72F;
    private static final float PIN_OUT = 14.4F / 16F;
    private static final float PIN_IN = 15.85F / 16F;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/block/keycard_reader.png");
    private static final float BLOOM = 0.8F;
    private static final float LX0 = 6F / 16F;
    private static final float LX1 = 10F / 16F;
    private static final float LY0 = 10.5F / 16F;
    private static final float LY1 = 11.25F / 16F;
    private static final float LZ = 15.05F / 16F;
    private static final float[] LIGHT = {LX1, LY0, LZ, LX0, LY0, LZ, LX0, LY1, LZ, LX1, LY1, LZ};
    private static final float[] LIGHT_UV = {10F / 16F, 3.75F / 16F, 6F / 16F, 3.75F / 16F, 6F / 16F, 3F / 16F, 10F / 16F, 3F / 16F};
    private static final int[] BLOOM_ARGB = new int[4];

    public KeycardReaderRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static float insertion(float t) {
        return insertion(t, KeycardReaderBE.READ_TICKS);
    }

    private static float insertion(float t, float out) {
        float slide = KeycardReaderBE.SLIDE_TICKS;
        if (t < 0 || t >= out + slide) return -1;
        if (t < slide) return t / slide;
        if (t < out) return 1;
        return 1 - (t - out) / slide;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(KeycardReaderBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null || be.getBlockState().getValue(KeycardReaderBlock.BOARD) == KeycardReaderBlock.Board.NONE) return;
        renderStatus(be, pose, buffers);
        boolean hack = be.animTrim.equals(KeycardReaderBE.HACK_ANIMATION);
        float f = insertion(be.getLevel().getGameTime() - be.animStart + partialTick,
                hack ? KeycardReaderBE.HACK_TICKS : KeycardReaderBE.READ_TICKS);
        if (f < 0) return;
        ItemStack card;
        if (hack) {
            card = new ItemStack(ZaryaMod.DOORJACK.get());
        } else {
            card = new ItemStack(ZaryaMod.idCard(dev.mirny.zarya.access.IdTier.ofTrim(be.animTrim)));
            card.set(ZaryaMod.ID_CARD_DATA.get(), new IdCardData("", "", be.animTrim, List.of()));
        }
        float pin = PIN_OUT + (PIN_IN - PIN_OUT) * f;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(KeycardReaderBlock.FACING).toYRot() + 180F));
        pose.translate(-0.5, 0, -0.5);
        pose.translate(8F / 16F, 6.5F / 16F, pin - 6F / 16F * SCALE);
        pose.mulPose(Axis.ZP.rotationDegrees(-90F));
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.scale(SCALE, SCALE, SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(card, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, be.getLevel(), 0);
        pose.popPose();
    }

    private static void renderStatus(KeycardReaderBE be, PoseStack pose, MultiBufferSource buffers) {
        if (be.getBlockState().getValue(KeycardReaderBlock.UNCOVERED)) return;
        ReaderOverride status = be.override;
        long time = be.getLevel().getGameTime();
        boolean burnt = be.getBlockState().getValue(KeycardReaderBlock.BOARD) == KeycardReaderBlock.Board.BURNT;
        if (burnt) status = Math.floorMod(time, 2L * ReaderOverride.FLASH_TICKS) < ReaderOverride.FLASH_TICKS
                ? ReaderOverride.EMERGENCY : ReaderOverride.LOCKED;
        if (!burnt && !status.lit(time)) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(KeycardReaderBlock.FACING).toYRot() + 180F));
        pose.translate(-0.5, 0, -0.5);
        PoseStack.Pose last = pose.last();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        int argb = status.argb();
        for (int v = 0; v < 4; v++) {
            vc.addVertex(last, LIGHT[v * 3], LIGHT[v * 3 + 1], LIGHT[v * 3 + 2])
                    .setColor(argb)
                    .setUv(LIGHT_UV[v * 2], LIGHT_UV[v * 2 + 1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(last, 0F, 0F, -1F);
        }
        java.util.Arrays.fill(BLOOM_ARGB, (Math.round(BLOOM * 255) << 24) | (argb & 0xFFFFFF));
        Glow.submit(last.pose(), LIGHT, BLOOM_ARGB, 4);
        pose.popPose();
    }
}
