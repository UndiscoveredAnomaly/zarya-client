package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Holding;
import dev.mirny.zarya.entity.CryoSeatEntity;
import dev.mirny.zarya.entity.StretcherEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class BodyClient {
    private static boolean lying;
    private static boolean helpless;
    private static boolean carrying;
    private static Entity vehicle;

    private BodyClient() {
    }

    static void state(boolean nowLying, boolean nowHelpless, boolean nowCarrying) {
        lying = nowLying;
        helpless = nowHelpless;
        carrying = nowCarrying;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Pose pose = mc.player.getVehicle() instanceof CryoSeatEntity ? null : lying && mc.player.isPassenger() ? Pose.SLEEPING : lying || KnockdownClient.down() || LimpClient.fallen() ? Pose.SWIMMING : null;
        if (carrying) {
            mc.options.keySprint.setDown(false);
            mc.player.setSprinting(false);
        }
        if (mc.player.getForcedPose() != pose) mc.player.setForcedPose(pose);
        Entity now = mc.player.getVehicle();
        if (now != vehicle && litter(now)) mc.gui.setOverlayMessage(Component.empty(), false);
        vehicle = now;
    }

    private static boolean litter(Entity entity) {
        return entity instanceof Player || entity instanceof StretcherEntity || entity instanceof CryoSeatEntity || entity instanceof dev.mirny.zarya.entity.BedSeatEntity;
    }

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getName().equals(VanillaGuiLayers.VEHICLE_HEALTH) && mc.player != null && litter(mc.player.getVehicle())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRender(RenderLivingEvent.Pre<?, ?> event) {
        if (dev.mirny.zarya.entity.BedSeatEntity.hidden(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && event.getEntity().getVehicle() == mc.player && !Holding.byNeck(event.getEntity()) && mc.options.getCameraType().isFirstPerson()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        if (!helpless) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        state(false, false, false);
        VitalsToast.clear();
    }
}
