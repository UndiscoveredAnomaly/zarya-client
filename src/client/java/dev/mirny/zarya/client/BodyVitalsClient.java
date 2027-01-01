package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.BodyVitals;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class BodyVitalsClient {
    private static final ConcurrentMap<UUID, BodyVitals> KNOWN = new ConcurrentHashMap<>();

    private BodyVitalsClient() {
    }

    static void put(BodyVitals vitals) {
        KNOWN.put(vitals.owner(), vitals);
    }

    public static BodyVitals of(UUID owner) {
        return KNOWN.get(owner);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        KNOWN.clear();
        HealthMeter.clear();
    }
}
