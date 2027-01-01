package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.entity.StretcherEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class StretcherRenderer extends EntityRenderer<StretcherEntity> {
    private static final String MODEL = "stretcher";
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/panel/stretcher/body.png");

    public StretcherRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5F;
    }

    @Override
    public void render(StretcherEntity stretcher, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        PanelModel model = PanelModel.get(MODEL);
        if (model != null) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, stretcher.yRotO, stretcher.getYRot())));
            pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
            pose.translate(-8, 0, -16);
            for (int p = 0; p < model.partNames.length; p++) {
                if (model.partNames[p].equals("straps") && !stretcher.isVehicle()) continue;
                for (int t = 0; t < model.textures.length; t++) {
                    if (model.parts[p][t].length == 0) continue;
                    PanelRenderer.write(buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t])), pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, light);
                }
            }
            pose.popPose();
        }
        super.render(stretcher, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(StretcherEntity stretcher) {
        return TEXTURE;
    }
}
