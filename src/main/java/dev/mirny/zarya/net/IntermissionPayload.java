package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record IntermissionPayload(boolean open, boolean running, int seconds, int shift, int connected, boolean myReady, String fallback,
                                  List<Ready> ready, List<Pref> prefs) implements CustomPacketPayload {
    public static final int OPEN = 0;
    public static final int LOCKED = 1;

    public record Ready(String name, String job) {
    }

    public record Pref(String key, int state, String note, int level) {
    }

    public static final Type<IntermissionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "intermission"));

    public static final StreamCodec<FriendlyByteBuf, IntermissionPayload> CODEC = StreamCodec.of(IntermissionPayload::write, IntermissionPayload::read);

    private static void write(FriendlyByteBuf buf, IntermissionPayload p) {
        buf.writeBoolean(p.open);
        buf.writeBoolean(p.running);
        buf.writeVarInt(p.seconds);
        buf.writeVarInt(p.shift);
        buf.writeVarInt(p.connected);
        buf.writeBoolean(p.myReady);
        buf.writeUtf(p.fallback, 48);
        buf.writeVarInt(p.ready.size());
        for (Ready r : p.ready) {
            buf.writeUtf(r.name, 48);
            buf.writeUtf(r.job, 64);
        }
        buf.writeVarInt(p.prefs.size());
        for (Pref e : p.prefs) {
            buf.writeUtf(e.key, 48);
            buf.writeVarInt(e.state);
            buf.writeUtf(e.note, 96);
            buf.writeVarInt(e.level);
        }
    }

    private static IntermissionPayload read(FriendlyByteBuf buf) {
        boolean open = buf.readBoolean();
        boolean running = buf.readBoolean();
        int seconds = buf.readVarInt();
        int shift = buf.readVarInt();
        int connected = buf.readVarInt();
        boolean myReady = buf.readBoolean();
        String fallback = buf.readUtf(48);
        int n = buf.readVarInt();
        List<Ready> ready = new ArrayList<>(n);
        for (int i = 0; i < n; i++) ready.add(new Ready(buf.readUtf(48), buf.readUtf(64)));
        int m = buf.readVarInt();
        List<Pref> prefs = new ArrayList<>(m);
        for (int i = 0; i < m; i++) prefs.add(new Pref(buf.readUtf(48), buf.readVarInt(), buf.readUtf(96), buf.readVarInt()));
        return new IntermissionPayload(open, running, seconds, shift, connected, myReady, fallback, ready, prefs);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IntermissionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().intermission(payload));
    }
}
