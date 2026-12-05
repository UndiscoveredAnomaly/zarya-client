package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public final class QpuItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final float GUI_ROT_X = 25;
    public static final float GUI_ROT_Y = 205;

    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/misc/white.png");
    private static final int MARK = 0xFFE02828;

    public QpuItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        PanelModel model = PanelModel.get(QpuMountRenderer.MODEL);
        if (model == null) return;
        int part = model.part("qpu");
        if (part < 0) return;
        boolean spent = stack.is(ZaryaMod.SPENT_QPU.get());

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.pushPose();
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        pose.translate(-8, -8, -6);
        for (int t = 0; t < model.textures.length; t++) {
            if (model.parts[part][t].length == 0) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            PanelRenderer.write(vc, pose.last(), model.parts[part][t], 0, 0, 0, null, 0, 0, light);
        }
        pose.popPose();

        if (spent && context == ItemDisplayContext.GUI) mark(pose, buffers);
        pose.popPose();
    }

    private static void mark(PoseStack pose, MultiBufferSource buffers) {
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationXYZ((float) Math.toRadians(GUI_ROT_X), (float) Math.toRadians(GUI_ROT_Y), 0).conjugate());
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for (float z : new float[]{0.9F, -0.9F}) {
            float x0 = -0.62F;
            float x1 = -0.34F;
            float y0 = 0.5F;
            float y1 = 0.56F;
            vc.addVertex(pose.last(), x0, y0, z).setColor(MARK).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(), 0, 0, 1);
            vc.addVertex(pose.last(), x1, y0, z).setColor(MARK).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(), 0, 0, 1);
            vc.addVertex(pose.last(), x1, y1, z).setColor(MARK).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(), 0, 0, 1);
            vc.addVertex(pose.last(), x0, y1, z).setColor(MARK).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose.last(), 0, 0, 1);
        }
        pose.popPose();
    }
}
