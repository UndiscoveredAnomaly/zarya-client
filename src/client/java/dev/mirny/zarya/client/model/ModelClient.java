package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.ModelEntry;
import dev.mirny.zarya.common.ModelHash;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;
import dev.mirny.zarya.common.ModelNames;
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
    private static final ModelPicker PICKER = new ModelPicker(new PickerActions());
    private static int nextTransfer = 1;

    private static final class PickerActions implements ModelPicker.Actions {
        @Override
        public String worn() {
            return own().hash();
        }

        @Override
        public void load(String choice) {
            if (!ModelClientCommands.load(choice)) PICKER.loadFailed();
        }

        @Override
        public void abandon() {
            if (FiguraSupport.present()) FiguraBridge.restore();
            apply(own());
        }

        @Override
        public void keep(ModelPicker.Upload upload, boolean asked) {
            if (upload.kind() == ModelKind.FIGURA) FiguraBridge.kept(upload.hash());
            if (asked) say("Model '" + upload.name() + "' has not changed.");
        }

        @Override
        public void send(ModelPicker.Upload upload) {
            if (upload.kind() == ModelKind.FIGURA) FiguraBridge.sent();
            else CpmBridge.sent(upload.hash(), upload.data());
            say("Uploading model '" + upload.name() + "'...");
            upload(upload.kind(), ModelNames.fit(upload.name(), ModelLimits.MAX_NAME), upload.data());
        }

        @Override
        public void clear() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) mc.player.connection.sendCommand("model clear");
        }

        @Override
        public void noAnswer() {
            say("The server did not answer.");
        }
    }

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
            if (entry.player().equals(localId())) answered(entry);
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

    private static void answered(ModelEntry entry) {
        ModelPicker.Answer answer = PICKER.answered(entry.hash(), System.currentTimeMillis());
        if (!FiguraSupport.present()) return;
        if (answer == ModelPicker.Answer.REFUSED) FiguraBridge.restore();
        else if (answer == ModelPicker.Answer.ACCEPTED && entry.kind() == ModelKind.FIGURA) FiguraBridge.accepted(entry.hash());
    }

    public static void pick(String choice, boolean clicked) {
        if (connected()) PICKER.want(choice, clicked);
    }

    public static boolean picking() {
        return PICKER.busy();
    }

    public static String wearing() {
        return PICKER.wearing();
    }

    public static String takeRefused() {
        return PICKER.takeRefused();
    }

    static boolean reload() {
        return PICKER.reload();
    }

    static void loaded(String choice, ModelKind kind, String name, byte[] data) {
        PICKER.loaded(new ModelPicker.Upload(choice, kind, name, ModelHash.sha256(data), data), System.currentTimeMillis());
    }

    static void loadFailed() {
        PICKER.loadFailed();
    }

    static boolean offer(String choice, ModelKind kind, String name, byte[] data) {
        return PICKER.offer(new ModelPicker.Upload(choice, kind, name, ModelHash.sha256(data), data), System.currentTimeMillis());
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

    private static ModelEntry own() {
        UUID id = localId();
        ModelEntry entry = ROSTER.get(id);
        return entry != null ? entry : ModelEntry.none(id);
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

    private static void upload(ModelKind kind, String name, byte[] data) {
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
        PICKER.tick(System.currentTimeMillis());
    }

    public static void reset() {
        PICKER.reset();
        ROSTER.clear();
        CpmBridge.reset();
        if (FiguraSupport.present()) FiguraBridge.reset();
    }
}
