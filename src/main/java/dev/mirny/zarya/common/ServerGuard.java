package dev.mirny.zarya.common;

import dev.mirny.zarya.ZaryaMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@EventBusSubscriber(modid = ZaryaMod.ID)
public final class ServerGuard {
    private ServerGuard() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        if (ServerLogic.present()) return;
        throw new IllegalStateException(event.getServer().isDedicatedServer()
                ? "Project ZARYA: this is the client jar. A server needs the server jar."
                : "Project ZARYA cannot run in singleplayer or on a LAN world. Join a ZARYA server.");
    }
}
