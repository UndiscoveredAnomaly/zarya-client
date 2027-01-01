package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.SuitSensors;
import dev.mirny.zarya.net.SuitSensorsPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CrewSensorsClient {
    private static SuitSensors mode = SuitSensors.DEFAULT;

    private CrewSensorsClient() {
    }

    public static SuitSensors mode() {
        return mode;
    }

    static void choose(SuitSensors now) {
        mode = now;
    }

    static void ask(SuitSensors wanted) {
        mode = wanted;
        PacketDistributor.sendToServer(new SuitSensorsPayload(wanted));
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        mode = SuitSensors.DEFAULT;
        CrewState.clear();
        dev.mirny.zarya.client.tablet.TabletScreen.forgetCrew();
    }
}
