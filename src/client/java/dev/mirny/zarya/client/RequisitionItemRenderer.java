package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class RequisitionItemRenderer extends BlockEntityWithoutLevelRenderer {
    public RequisitionItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        String id = stack.is(ZaryaMod.STAMP_GRANTED.get()) ? "stamp_granted" : stack.is(ZaryaMod.STAMP_DENIED.get()) ? "stamp_denied" : CrateRenderer.MODEL;
        PanelModel model = PanelModel.get(id);
        if (model == null) return;
        boolean crate = id.equals(CrateRenderer.MODEL);
        String[] names = crate ? new String[]{"static", "lid", "latch"} : new String[]{"static"};
        pose.pushPose();
        pose.translate(0.5, crate ? 0.25 : 0.1, 0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        pose.translate(-8, 0, -8);
        for (String name : names) {
            int part = model.part(name);
            if (part < 0) continue;
            for (int t = 0; t < model.textures.length; t++) {
                if (model.parts[part][t].length == 0) continue;
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, 0, null, 0, 0, light);
            }
        }
        pose.popPose();
    }
}
