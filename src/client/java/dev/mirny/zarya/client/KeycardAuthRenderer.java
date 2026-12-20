package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.KeycardAuthBE;
import dev.mirny.zarya.block.KeycardAuthBlock;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.chat.IntercomSlide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class KeycardAuthRenderer implements BlockEntityRenderer<KeycardAuthBE> {
    private static final net.minecraft.resources.ResourceLocation WHITE =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("zarya", "textures/misc/white.png");
    private static final float SCALE = 0.72F;
    private static final float HANDLE_END = 12.9F;
    private static final float CARD_HALF = 6F * SCALE;
    private static final float SLOT_X = 5.5F;
    private static final float SLOT_Y = 8F;
    private static final float LAMP_X0 = 7.4F / 16F;
    private static final float LAMP_X1 = 8.1F / 16F;
    private static final float LAMP_Y0 = 5.9F / 16F;
    private static final float LAMP_Y1 = 10.1F / 16F;
    private static final float LAMP_Z = 14.84F / 16F;

    public KeycardAuthRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(KeycardAuthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        renderCard(be, partialTick, pose, buffers, light);
        renderLamp(be, partialTick, pose, buffers);
    }

    private static void faced(KeycardAuthBE be, PoseStack pose) {
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(KeycardAuthBlock.FACING).toYRot() + 180F));
        pose.translate(-0.5, 0, -0.5);
    }

    private void renderCard(KeycardAuthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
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
        faced(be, pose);
        pose.translate(SLOT_X / 16F, SLOT_Y / 16F, (HANDLE_END - out + CARD_HALF) / 16F);
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.scale(SCALE, SCALE, SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(shown, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, be.getLevel(), 0);
        pose.popPose();
    }

    private void renderLamp(KeycardAuthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        AlertCode code = be.displayCode();
        if (code == null) return;
        boolean on = be.displaySender() || Math.floorMod((long) Math.floor(be.getLevel().getGameTime() + partialTick), 8L) < 4;
        if (!on) return;
        int argb = 0xFF000000 | (code == AlertCode.EPSILON ? 0xFFFFFF : code.rgb());
        pose.pushPose();
        faced(be, pose);
        PoseStack.Pose m = pose.last();
        VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.face());
        vertex(vc, m, LAMP_X0, LAMP_Y0, argb);
        vertex(vc, m, LAMP_X1, LAMP_Y0, argb);
        vertex(vc, m, LAMP_X1, LAMP_Y1, argb);
        vertex(vc, m, LAMP_X0, LAMP_Y1, argb);
        pose.popPose();
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose m, float x, float y, int argb) {
        vc.addVertex(m, x, y, LAMP_Z)
                .setColor(argb)
                .setUv(0.5F, 0.5F)
                .setLight(LightTexture.FULL_BRIGHT);
    }
}
