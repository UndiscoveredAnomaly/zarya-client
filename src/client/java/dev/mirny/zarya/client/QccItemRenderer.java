package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.common.SynthView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class QccItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final float SCALE = 1.5F;

    public QccItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        PanelModel model = PanelModel.get(SynthRenderer.MODEL);
        if (model == null) return;
        int part = model.part("qcc");
        if (part < 0) return;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(SCALE / 16F, SCALE / 16F, SCALE / 16F);
        pose.translate(0, -(SynthView.CHIP_Y - 0.4F), 0);
        for (int t = 0; t < model.textures.length; t++) {
            float[] data = model.parts[part][t];
            if (data.length == 0) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            PanelRenderer.write(vc, pose.last(), data, 0, 0, 0, null, 0, 0, light);
        }
        pose.popPose();
    }
}
