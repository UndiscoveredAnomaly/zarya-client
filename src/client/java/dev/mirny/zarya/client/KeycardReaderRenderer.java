package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.block.KeycardReaderBE;
import dev.mirny.zarya.block.KeycardReaderBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class KeycardReaderRenderer implements BlockEntityRenderer<KeycardReaderBE> {
    private static final float SCALE = 0.72F;
    private static final float PIN_OUT = 14.4F / 16F;
    private static final float PIN_IN = 15.85F / 16F;

    public KeycardReaderRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static float insertion(float t) {
        float slide = KeycardReaderBE.SLIDE_TICKS;
        float out = KeycardReaderBE.READ_TICKS;
        if (t < 0 || t >= out + slide) return -1;
        if (t < slide) return t / slide;
        if (t < out) return 1;
        return 1 - (t - out) / slide;
    }

    @Override
    public void render(KeycardReaderBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        float f = insertion(be.getLevel().getGameTime() - be.animStart + partialTick);
        if (f < 0) return;
        ItemStack card = new ItemStack(ZaryaMod.ID_CARD.get());
        card.set(ZaryaMod.ID_CARD_DATA.get(), new IdCardData("", "", be.animTrim, List.of()));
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
}
