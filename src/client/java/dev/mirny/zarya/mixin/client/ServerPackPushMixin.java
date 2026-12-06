package dev.mirny.zarya.mixin.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.class)
public abstract class ServerPackPushMixin {
    private static final Map<UUID, String> zarya$seen = new HashMap<>();

    @Shadow
    protected Connection connection;

    @Inject(method = "handleResourcePackPush", at = @At("HEAD"), cancellable = true)
    private void zarya$reuseLoadedPack(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        UUID id = packet.id();
        boolean loaded = mc.getResourcePackRepository().getSelectedIds().stream().anyMatch(name -> name.endsWith("/" + id));
        String hash = packet.hash();
        if (loaded && hash.equals(zarya$seen.get(id))) {
            connection.send(new ServerboundResourcePackPacket(id, ServerboundResourcePackPacket.Action.ACCEPTED));
            connection.send(new ServerboundResourcePackPacket(id, ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
            ci.cancel();
            return;
        }
        if (loaded) mc.getDownloadedPackSource().cleanupAfterDisconnect();
        zarya$seen.put(id, hash);
    }
}
