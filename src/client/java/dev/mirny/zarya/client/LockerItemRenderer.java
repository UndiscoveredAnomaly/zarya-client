package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.block.LockerBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class LockerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public LockerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof LockerBlock block)) return;
        PanelModel model = PanelModel.get(block.skin().id());
        if (model == null) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        pose.translate(-8, 0, -8);
        for (String name : new String[]{"static", "door", "light"}) {
            int part = model.part(name);
            if (part < 0) continue;
            boolean lamp = name.equals("light");
            for (int t = 0; t < model.textures.length; t++) {
                if (model.parts[part][t].length == 0) continue;
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                if (lamp) PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, 0xFF000000 | LockerRenderer.LOCKED_RGB);
                else PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, 0, null, 0, 0, light);
            }
        }
        pose.popPose();
    }
}
