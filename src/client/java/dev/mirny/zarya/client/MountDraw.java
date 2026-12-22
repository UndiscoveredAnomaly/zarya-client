package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;

final class MountDraw {
    private MountDraw() {
    }

    static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    static void face(PoseStack pose, Direction facing) {
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
    }

    static void part(PanelModel model, String name, PoseStack pose, MultiBufferSource buffers, int light) {
        int p = model.part(name);
        if (p < 0) return;
        for (int t = 0; t < model.textures.length; t++) {
            float[] quads = model.parts[p][t];
            if (quads == null || quads.length == 0) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, model.emissive[t] ? LightTexture.FULL_BRIGHT : light, 0xFFFFFFFF);
        }
    }

    static void hinged(PanelModel model, PoseStack pose, MultiBufferSource buffers, int light, float y, float z, float degrees) {
        pose.pushPose();
        pose.translate(8, y, z);
        pose.mulPose(Axis.XP.rotationDegrees(-degrees));
        pose.translate(-8, -y, -z);
        part(model, "handle", pose, buffers, light);
        pose.popPose();
    }

    static float step(double now, double last) {
        return last < 0 ? 0 : (float) Math.max(0, Math.min(5, now - last));
    }
}
