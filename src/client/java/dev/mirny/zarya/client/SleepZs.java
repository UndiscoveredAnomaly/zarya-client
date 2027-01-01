package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.entity.SleeperEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class SleepZs {
    private static final RenderType TYPE = RenderType.text(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/entity/sleep_z.png"));
    private static final int COUNT = 3;
    private static final double SECONDS = 3;
    private static final double RISE = 0.82;
    private static final double START = 0.09;
    private static final double GROWTH = 0.12;
    private static final double SHADOW = 0.12;

    private SleepZs() {
    }

    static void draw(SleeperEntity body, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        double time = (body.tickCount + partialTick) / 20.0 + body.getId() * 0.37;
        double rad = Math.toRadians(Mth.rotLerp(partialTick, body.yRotO, body.getYRot()));
        boolean slumped = body.slumped();
        double ahead = slumped ? 0.35 : 0;
        double beside = slumped ? 0 : 1.55;
        double x = -Math.sin(rad) * ahead - Math.cos(rad) * beside;
        double z = Math.cos(rad) * ahead + Math.sin(rad) * beside;
        double y = slumped ? 1.5 : 0.5;
        VertexConsumer out = buffers.getBuffer(TYPE);
        for (int i = 0; i < COUNT; i++) {
            double age = (time / SECONDS + i / (double) COUNT) % 1;
            double alpha = Math.min(1, age * 6) * Math.min(1, (1 - age) * 2.2);
            double size = START + GROWTH * age;
            pose.pushPose();
            pose.translate(x, y + age * RISE, z);
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            double drift = 0.15 + 0.41 * age + 0.09 * Math.sin(age * 7 + i);
            quad(out, pose.last(), drift + size * SHADOW, -size * SHADOW, -0.004, size, 0x20262E, alpha);
            quad(out, pose.last(), drift, 0, 0, size, 0xFFFFFF, alpha);
            pose.popPose();
        }
    }

    private static void quad(VertexConsumer out, PoseStack.Pose at, double x, double y, double z, double size, int rgb, double alpha) {
        int colour = rgb | (int) (255 * alpha) << 24;
        float h = (float) size / 2;
        float[][] corners = {{-h, -h, 0, 1}, {h, -h, 1, 1}, {h, h, 1, 0}, {-h, h, 0, 0}};
        for (float[] c : corners) {
            out.addVertex(at, (float) x + c[0], (float) y + c[1], (float) z).setColor(colour).setUv(c[2], c[3]).setLight(LightTexture.FULL_BRIGHT);
        }
    }
}
