package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.block.KeycardAuthBE;
import dev.mirny.zarya.block.KeycardAuthBlock;
import dev.mirny.zarya.block.AuthScreenLayout;
import dev.mirny.zarya.client.monitor.AuthScreen;
import dev.mirny.zarya.item.IdCardItem;
import dev.mirny.zarya.common.chat.IntercomSlide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class KeycardAuthRenderer implements BlockEntityRenderer<KeycardAuthBE> {
    private static final float SCALE = 0.72F;
    private static final float HANDLE_END = 12.9F;
    private static final float CARD_HALF = 6F * SCALE;
    private static final float SLOT_X = 5.5F;
    private static final float SLOT_Y = 8F;
    private static final float GLASS_Z = 14.84F;
    private static final double RANGE = 16;
    private final net.minecraft.client.gui.Font font;

    public KeycardAuthRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(KeycardAuthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        renderCard(be, partialTick, pose, buffers, light);
        renderScreen(be, partialTick, pose, buffers);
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

    private void renderScreen(KeycardAuthBE be, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(be.getBlockPos().getCenter()) > RANGE * RANGE) return;
        long now = be.getLevel().getGameTime();
        boolean talking = be.talking(now);
        String name = be.card().isEmpty() ? "" : IdCardItem.data(be.card()).name().toUpperCase(java.util.Locale.ROOT);
        float window = 2;
        AuthScreen.View view = new AuthScreen.View(!be.card().isEmpty(), name, be.request(), be.sender(), (be.until() - now - partialTick) / 20F, window,
                talking ? be.title() : "", talking ? be.line() : "", be.bad(), be.protection());
        pose.pushPose();
        faced(be, pose);
        float kx = (float) ((AuthScreenLayout.X1 - AuthScreenLayout.X0) / 16 / AuthScreenLayout.W);
        float ky = (float) ((AuthScreenLayout.Y1 - AuthScreenLayout.Y0) / 16 / AuthScreenLayout.H);
        Matrix4f plane = new Matrix4f(-kx, 0, 0, 0, 0, -ky, 0, 0, 0, 0, -kx, 0,
                (float) AuthScreenLayout.X1 / 16, (float) AuthScreenLayout.Y1 / 16, GLASS_Z / 16, 1);
        MonitorRenderer.Painter painter = new MonitorRenderer.Painter(new Matrix4f(pose.last().pose()).mul(plane), buffers, font);
        AuthScreen.draw(painter, view);
        painter.flush();
        pose.popPose();
    }
}
