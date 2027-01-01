package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.HyposprayItem;
import dev.mirny.zarya.net.HypoSprayPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
final class HypoClicks {
    private static boolean held;

    private HypoClicks() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || mc.player == null || !(mc.player.getMainHandItem().getItem() instanceof HyposprayItem)) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (held) return;
        held = true;
        PacketDistributor.sendToServer(new HypoSprayPayload());
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().options.keyAttack.isDown()) held = false;
    }
}
