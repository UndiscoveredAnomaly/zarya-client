package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.NeckBreak;
import dev.mirny.zarya.common.NeckHolder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class LimpClient {
    private static final double NO_TURN = -1.0 / 3.0;
    private static final float FALL_TICKS = 9F;
    private static final float REST_TICKS = 5F;
    private static final float HALF_THICKNESS = 0.14F;
    private static final int FORGET = 600;

    private static final class Limp {
        final LivingEntity body;
        int ticks;
        int free = -1;
        int ground = -1;
        float yaw;

        Limp(LivingEntity body) {
            this.body = body;
        }
    }

    private static final Map<Integer, Limp> LIMP = new HashMap<>();
    private static int rooted;

    private LimpClient() {
    }

    static void start(int holderId, int victimId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (holderId < 0) {
            end(LIMP.remove(victimId));
            return;
        }
        if (mc.level.getEntity(victimId) instanceof LivingEntity body) LIMP.put(victimId, new Limp(body));
        Entity holder = mc.level.getEntity(holderId);
        if (holder instanceof NeckHolder hands) hands.zarya$breakNeck();
        if (holder != null && holder == mc.player) {
            rooted = NeckBreak.ROOTED;
            mc.player.setSprinting(false);
            mc.player.setDeltaMovement(0, Math.min(0, mc.player.getDeltaMovement().y), 0);
        }
    }

    static boolean rooted() {
        return rooted > 0;
    }

    static boolean dying() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && of(player) != null;
    }

    private static Limp of(LivingEntity body) {
        if (LIMP.isEmpty()) return null;
        Limp limp = LIMP.get(body.getId());
        return limp != null && limp.body == body ? limp : null;
    }

    private static void end(Limp limp) {
        if (limp != null && limp.body == Minecraft.getInstance().player) ((LocalPlayer) limp.body).setForcedPose(null);
    }

    private static float partial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        if (rooted > 0) rooted--;
        LIMP.entrySet().removeIf(entry -> {
            Limp limp = entry.getValue();
            limp.ticks++;
            boolean freed = !limp.body.isPassenger();
            if (limp.ticks > FORGET || mc.level.getEntity(entry.getKey()) != limp.body || freed && limp.ticks < NeckBreak.TWIST) {
                end(limp);
                return true;
            }
            if (!freed) {
                limp.yaw = limp.body.yBodyRot;
                return false;
            }
            limp.free++;
            if (limp.ground >= 0 || limp.free > 3 && limp.body.onGround()) limp.ground++;
            if (limp.body == mc.player) mc.player.setForcedPose(Pose.SWIMMING);
            return false;
        });
    }

    public static boolean bends(LivingEntity body) {
        Limp limp = of(body);
        return limp != null && NeckBreak.limp(limp.ticks + partial()) > 0F;
    }

    public static boolean turnBody(LivingEntity body, PoseStack stack, float yaw, float partial) {
        Limp limp = of(body);
        if (limp == null || limp.ticks + partial <= NeckBreak.TWIST) return false;
        float t = limp.ticks + partial;
        float height = body.getDimensions(Pose.STANDING).height();
        if (limp.free < 0) {
            stack.mulPose(Axis.YP.rotationDegrees(180F - yaw));
            float neck = height * 0.8F;
            float drag = (float) Math.sin(Math.PI * Mth.clamp((t - NeckBreak.SWING) / (NeckBreak.TOSS + 2F - NeckBreak.SWING), 0F, 1F));
            stack.translate(0F, neck, 0F);
            stack.mulPose(Axis.ZP.rotationDegrees(38F * drag + 5F * NeckBreak.sway(t)));
            stack.mulPose(Axis.XP.rotationDegrees(9F * NeckBreak.sway(t)));
            stack.translate(0F, -neck, 0F);
            return true;
        }
        float down = NeckBreak.ease((limp.free + partial) / FALL_TICKS);
        stack.mulPose(Axis.YP.rotationDegrees(180F - limp.yaw));
        stack.translate(0F, Mth.lerp(down, height * 0.5F, HALF_THICKNESS), 0F);
        stack.mulPose(Axis.YP.rotationDegrees(110F * down));
        stack.mulPose(Axis.XP.rotationDegrees(90F * down));
        stack.mulPose(Axis.YP.rotationDegrees(360F * down));
        stack.translate(0F, -height * 0.5F, 0F);
        return true;
    }

    public static void pose(HumanoidModel<?> model, LivingEntity body) {
        Limp limp = of(body);
        if (limp == null) return;
        float t = limp.ticks + partial();
        float l = NeckBreak.limp(t);
        if (l <= 0F) return;
        float sway = NeckBreak.sway(t);
        float air = limp.free < 0 ? 0F : NeckBreak.ease((limp.free + partial()) / 5F);
        float rest = limp.ground < 0 ? 0F : NeckBreak.ease((limp.ground + partial()) / REST_TICKS);
        part(model.head, l, air, rest, 0.4F, 0.45F, 0.8F + 0.25F * sway, 0.2F, 0.3F, 0.7F, 0.05F, 1.15F, 0.25F);
        part(model.body, l, air, rest, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F);
        part(model.rightArm, l, air, rest, 0.06F + 0.5F * sway, 0F, 0.07F, -1.9F, 0F, 0.7F, 0F, 0F, 1.05F);
        part(model.leftArm, l, air, rest, -0.04F + 0.4F * sway, 0F, -0.07F, -2.3F, 0F, -0.6F, 0F, 0F, -2.35F);
        part(model.rightLeg, l, air, rest, 0.07F + 0.35F * sway, 0.15F, 0.03F, -0.55F, 0F, 0.12F, 0F, 0.35F, 0.2F);
        part(model.leftLeg, l, air, rest, -0.05F + 0.45F * sway, -0.12F, -0.03F, 0.45F, 0F, -0.1F, 0F, -0.2F, -0.05F);
        model.hat.copyFrom(model.head);
    }

    public static void pose(ModelPart head, ModelPart rightLeg, ModelPart leftLeg, LivingEntity body) {
        Limp limp = of(body);
        if (limp == null) return;
        float t = limp.ticks + partial();
        float l = NeckBreak.limp(t);
        if (l <= 0F) return;
        float sway = NeckBreak.sway(t);
        float air = limp.free < 0 ? 0F : NeckBreak.ease((limp.free + partial()) / 5F);
        float rest = limp.ground < 0 ? 0F : NeckBreak.ease((limp.ground + partial()) / REST_TICKS);
        part(head, l, air, rest, 0.4F, 0.45F, 0.8F + 0.25F * sway, 0.2F, 0.3F, 0.7F, 0.05F, 1.15F, 0.25F);
        part(rightLeg, l, air, rest, 0.07F + 0.35F * sway, 0F, 0F, -0.55F, 0F, 0F, 0F, 0.2F, 0.15F);
        part(leftLeg, l, air, rest, -0.05F + 0.45F * sway, 0F, 0F, 0.45F, 0F, 0F, 0F, -0.2F, -0.05F);
    }

    private static void part(ModelPart part, float l, float air, float rest, float hx, float hy, float hz, float ax, float ay, float az, float rx, float ry, float rz) {
        float fly = air * (1F - rest);
        float hang = 1F - Math.max(air, rest);
        part.xRot = Mth.lerp(l, part.xRot, hx * hang + ax * fly + rx * rest);
        part.yRot = Mth.lerp(l, part.yRot, hy * hang + ay * fly + ry * rest);
        part.zRot = Mth.lerp(l, part.zRot, hz * hang + az * fly + rz * rest);
    }

    @SubscribeEvent
    public static void onTurn(CalculatePlayerTurnEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Limp limp = player == null ? null : of(player);
        if (limp != null && limp.ticks >= NeckBreak.TWIST) event.setMouseSensitivity(NO_TURN);
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Limp limp = player == null || !Minecraft.getInstance().options.getCameraType().isFirstPerson() ? null : of(player);
        if (limp == null) return;
        float t = limp.ticks + (float) event.getPartialTick();
        float l = NeckBreak.limp(t);
        float rest = limp.free < 0 ? 0F : NeckBreak.ease((limp.free + (float) event.getPartialTick()) / FALL_TICKS);
        event.setRoll(event.getRoll() + l * (48F + 8F * NeckBreak.sway(t)) + 30F * rest);
        event.setPitch(event.getPitch() + l * 14F - 24F * rest);
    }

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Limp limp = player == null ? null : of(player);
        if (limp == null) return;
        float dark = Mth.clamp((limp.ticks - NeckBreak.TOSS - 10F) / (NeckBreak.LIE - 25F), 0F, 1F);
        if (dark > 0F) event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), (int) (dark * 255F) << 24);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        LIMP.clear();
        rooted = 0;
    }
}
