package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.ModelEntry;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;
import dev.mirny.zarya.net.ModelChangedPayload;
import dev.mirny.zarya.net.ModelChunkPayload;
import dev.mirny.zarya.net.ModelDataPayload;
import dev.mirny.zarya.net.ModelPingPayload;
import dev.mirny.zarya.net.ModelRequestPayload;
import dev.mirny.zarya.net.ModelRosterPayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ModelClient {
    private static final Map<UUID, ModelEntry> ROSTER = new ConcurrentHashMap<>();
    private static int nextTransfer = 1;

    private ModelClient() {
    }

    public static void handle(CustomPacketPayload payload) {
        if (payload instanceof ModelRosterPayload roster) {
            ROSTER.clear();
            for (ModelEntry entry : roster.entries()) {
                ROSTER.put(entry.player(), entry);
                apply(entry);
            }
        } else if (payload instanceof ModelChangedPayload changed) {
            ModelEntry entry = changed.entry();
            if (entry.kind() == ModelKind.NONE) ROSTER.remove(entry.player());
            else ROSTER.put(entry.player(), entry);
            apply(entry);
        } else if (payload instanceof ModelDataPayload data) {
            ModelEntry owner = ROSTER.get(data.owner());
            if (owner == null) {
                CpmBridge.receive(data.owner(), data.hash(), data.data());
                if (FiguraSupport.present()) FiguraBridge.receive(data.owner(), data.hash(), data.data());
            } else if (owner.kind() == ModelKind.CPM) CpmBridge.receive(data.owner(), data.hash(), data.data());
            else if (owner.kind() == ModelKind.FIGURA && FiguraSupport.present()) FiguraBridge.receive(data.owner(), data.hash(), data.data());
        } else if (payload instanceof ModelPingPayload ping) {
            if (FiguraSupport.present()) FiguraBridge.receivePing(ping.owner(), ping.id(), ping.data());
        }
    }

    private static void apply(ModelEntry entry) {
        if (entry.kind() == ModelKind.CPM) CpmBridge.show(entry);
        else CpmBridge.forget(entry.player());
        if (!FiguraSupport.present()) return;
        if (entry.kind() == ModelKind.FIGURA) FiguraBridge.show(entry);
        else FiguraBridge.hide(entry.player());
    }

    public static ModelEntry entryOf(UUID player) {
        return ROSTER.get(player);
    }

    public static UUID localId() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null ? mc.player.getUUID() : mc.getUser().getProfileId();
    }

    public static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal(text));
    }

    public static boolean connected() {
        return Minecraft.getInstance().getConnection() != null;
    }

    public static void request(UUID owner, String hash) {
        PacketDistributor.sendToServer(new ModelRequestPayload(owner, hash));
    }

    public static void upload(ModelKind kind, String name, byte[] data) {
        int transfer = nextTransfer++;
        int offset = 0;
        while (offset < data.length) {
            int length = Math.min(ModelLimits.CHUNK_SIZE, data.length - offset);
            byte[] part = new byte[length];
            System.arraycopy(data, offset, part, 0, length);
            PacketDistributor.sendToServer(new ModelChunkPayload(kind.id(), transfer, data.length, offset, name, part));
            offset += length;
        }
    }

    public static void tick() {
        DetailSettings.applyDefaults();
        CpmBridge.tick();
        if (FiguraSupport.present()) FiguraBridge.tick();
    }

    public static void reset() {
        ROSTER.clear();
        CpmBridge.reset();
        if (FiguraSupport.present()) FiguraBridge.reset();
    }
}
