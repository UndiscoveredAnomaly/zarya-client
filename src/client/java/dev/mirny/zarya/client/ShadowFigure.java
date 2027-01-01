package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.FrustumClip;
import dev.mirny.zarya.net.HallucinationFigurePayload;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ShadowFigure {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/entity/shadow_figure.png");
    private static final long FLASH_MILLIS = 100;
    private static final long GIVE_UP_MILLIS = 30_000;
    private static final float PLAYER_SCALE = 0.9375F;
    private static final float MODEL_HEIGHT = 2.0F;
    private static final double[][] BOXES = {
            {-0.281, 1.469, -0.281, 0.281, 2.031, 0.281},
            {-0.516, 0.734, -0.141, 0.516, 1.516, 0.141},
            {-0.266, 0.0, -0.141, 0.266, 0.766, 0.141}};
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

    private static PlayerModel<LocalPlayer> model;
    private static HallucinationFigurePayload figure;
    private static ClientLevel level;
    private static long shownAt;
    private static long seenAt;

    private ShadowFigure() {
    }

    static void show(HallucinationFigurePayload payload) {
        figure = payload;
        level = Minecraft.getInstance().level;
        shownAt = Util.getMillis();
        seenAt = 0;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || figure == null) return;
        Minecraft mc = Minecraft.getInstance();
        long now = Util.getMillis();
        if (mc.level != level || mc.player == null || seenAt == 0 && now - shownAt > GIVE_UP_MILLIS) {
            figure = null;
            return;
        }
        if (seenAt != 0 && now - seenAt >= FLASH_MILLIS) {
            figure = null;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMBIENT_CAVE.value(), 1.0F, 1.0F));
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        float yaw = (float) Math.toDegrees(Math.atan2(figure.x() - cam.x, cam.z - figure.z()));
        draw(mc, event.getPoseStack(), cam, yaw);
        if (seenAt == 0 && inView(mc, cam, yaw, new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()))) seenAt = now;
    }

    private static void draw(Minecraft mc, PoseStack pose, Vec3 cam, float yaw) {
        if (model == null) model = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        model.young = false;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.entityCutoutNoCull(SKIN);
        float tall = figure.height() / MODEL_HEIGHT;
        pose.pushPose();
        pose.translate(figure.x() - cam.x, figure.y() - cam.y, figure.z() - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(-PLAYER_SCALE, -tall, PLAYER_SCALE);
        pose.translate(0.0F, -1.501F, 0.0F);
        model.renderToBuffer(pose, buffers.getBuffer(type), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        buffers.endBatch(type);
    }

    private static boolean inView(Minecraft mc, Vec3 cam, float yaw, Matrix4f view) {
        boolean onScreen = false;
        boolean clear = false;
        double cos = Math.cos(Math.toRadians(yaw));
        double sin = Math.sin(Math.toRadians(yaw));
        double tall = figure.height() / MODEL_HEIGHT;
        for (double[] box : BOXES) {
            Vec3[] corners = new Vec3[8];
            float[][] clip = new float[8][];
            for (int i = 0; i < 8; i++) {
                double x = box[(i & 1) == 0 ? 0 : 3] * PLAYER_SCALE;
                double y = box[(i & 2) == 0 ? 1 : 4] * tall;
                double z = box[(i & 4) == 0 ? 2 : 5] * PLAYER_SCALE;
                corners[i] = new Vec3(figure.x() + x * cos - z * sin, figure.y() + y, figure.z() + x * sin + z * cos);
                Vector4f point = view.transform(new Vector4f((float) (corners[i].x - cam.x), (float) (corners[i].y - cam.y), (float) (corners[i].z - cam.z), 1.0F));
                clip[i] = new float[] {point.x, point.y, point.z, point.w};
            }
            for (int[] face : FACES) {
                if (!onScreen) onScreen = FrustumClip.visible(new float[][] {clip[face[0]], clip[face[1]], clip[face[2]], clip[face[3]]});
            }
            Vec3 middle = corners[0].add(corners[7]).scale(0.5);
            for (int i = 0; i <= 8 && !clear; i++) {
                Vec3 to = i == 8 ? middle : corners[i].lerp(middle, 0.05);
                clear = mc.level.clip(new ClipContext(cam, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
            }
        }
        return onScreen && clear;
    }
}
