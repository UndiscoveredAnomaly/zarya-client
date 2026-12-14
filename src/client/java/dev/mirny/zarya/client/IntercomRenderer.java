package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.IntercomBE;
import dev.mirny.zarya.block.IntercomBlock;
import dev.mirny.zarya.common.chat.IntercomSlide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class IntercomRenderer implements BlockEntityRenderer<IntercomBE> {
    private static final float SCALE = 0.72F;
    private static final float HANDLE_END = 12.9F;
    private static final float CARD_HALF = 6F * SCALE;
    private static final float SLOT_X = 4.25F;
    private static final float SLOT_Y = 8F;

    public IntercomRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(IntercomBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        float t = be.getLevel().getGameTime() - be.slideStart() + partialTick;
        ItemStack shown;
        float seated;
        if (!be.card().isEmpty()) {
            shown = be.card();
            seated = IntercomSlide.seated(t, true);
        } else if (!be.slideOut().isEmpty() && !IntercomSlide.done(t)) {
            shown = be.slideOut();
            seated = IntercomSlide.seated(t, false);
        } else {
            return;
        }
        float out = IntercomSlide.pulledOut(seated);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(IntercomBlock.FACING).toYRot() + 180F));
        pose.translate(-0.5, 0, -0.5);
        pose.translate(SLOT_X / 16F, SLOT_Y / 16F, (HANDLE_END - out + CARD_HALF) / 16F);
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.scale(SCALE, SCALE, SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(shown, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, be.getLevel(), 0);
        pose.popPose();
    }
}
