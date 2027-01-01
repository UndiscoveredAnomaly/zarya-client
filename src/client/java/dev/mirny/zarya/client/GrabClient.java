package dev.mirny.zarya.client;

import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Holding;
import dev.mirny.zarya.common.NeckBreak;
import dev.mirny.zarya.common.NeckHolder;
import dev.mirny.zarya.net.GrabActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class GrabClient {
    private static final float ARM_IN = -0.6F;
    private static final float ARM_UP = 0.25F;
    private static final float ARM_OUT = -0.1F;
    private static boolean strong;
    private static boolean pressUsed;
    private static boolean wasHeld;

    private GrabClient() {
    }

    static void strong(boolean now) {
        strong = now;
    }

    static boolean held() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof Player && Holding.byNeck(player);
    }

    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        boolean fresh = !pressUsed;
        if (event.isUseItem()) pressUsed = true;
        Minecraft mc = Minecraft.getInstance();
        if (event.isCanceled() || !strong || mc.player == null) return;
        if (LimpClient.rooted()) {
            stop(event);
            return;
        }
        boolean inspecting = InspectHud.MODIFIER.isDown();
        if (mc.player.getFirstPassenger() != null) {
            if (!Holding.byNeck(mc.player.getFirstPassenger())) return;
            stop(event);
            if (inspecting) return;
            if (event.isUseItem() && fresh) send(GrabActionPayload.SNAP, 0);
            else if (event.isAttack()) send(GrabActionPayload.THROW, 0);
            return;
        }
        if (inspecting || !fresh || !event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!mc.player.getMainHandItem().isEmpty() || mc.player.isShiftKeyDown() || mc.player.isPassenger()) return;
        if (!(mc.hitResult instanceof EntityHitResult hit) || !Holding.canHold(hit.getEntity())) return;
        stop(event);
        send(GrabActionPayload.GRAB, hit.getEntity().getId());
    }

    private static void stop(InputEvent.InteractionKeyMappingTriggered event) {
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    private static void send(int action, int target) {
        PacketDistributor.sendToServer(new GrabActionPayload(action, target));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyUse.isDown()) pressUsed = false;
        boolean held = held();
        if (held && !wasHeld) mc.gui.setOverlayMessage(Component.empty(), false);
        wasHeld = held;
    }

    @SubscribeEvent
    public static void onTickEnd(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        for (Player holder : mc.level.players()) {
            for (Entity rider : holder.getPassengers()) {
                if (!(rider instanceof LivingEntity body) || !body.isAlive() || !Holding.byNeck(body) || ((NeckHolder) holder).zarya$breakTicks() >= NeckBreak.TWIST) continue;
                float kick = 0.3F + 0.6F * Math.max(0F, (float) Math.sin(body.tickCount * 0.17F));
                body.walkAnimation.setSpeed(kick);
                body.walkAnimation.update(kick, 0.4F);
            }
        }
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND || player.getFirstPassenger() == null || !Holding.byNeck(player.getFirstPassenger())) return;
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;
        int ticks = ((NeckHolder) player).zarya$breakTicks();
        float t = ticks < 0 ? -1F : ticks + event.getPartialTick();
        float pull = NeckBreak.pull(t);
        event.getPoseStack().mulPose(Axis.XP.rotationDegrees(event.getInterpolatedPitch()));
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(-NeckBreak.swing(t) * side));
        event.getPoseStack().translate(ARM_IN * side, ARM_UP - 0.12F * pull, ARM_OUT + 0.12F * pull);
        event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(28F * side * NeckBreak.limp(t) * pull));
    }

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.VEHICLE_HEALTH) && held()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        strong = false;
        pressUsed = false;
    }
}
