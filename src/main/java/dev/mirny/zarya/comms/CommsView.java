package dev.mirny.zarya.comms;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record CommsView(int kind, boolean director, int alert, String alertBy, int lockMask, int cooldown,
                        List<Entry> transcript, boolean head, int evacState, int evacMinutes) {
    public static final int EVAC_AVAILABLE = 0;
    public static final int EVAC_CALLED = 1;
    public static final int EVAC_DISABLED = 2;
    public static final int EVAC_DEPARTED = 3;
    public static final int EVAC_LOCKED = 4;

    public static final CommsView EMPTY = new CommsView(0, false, 0, "", 0, 0, List.of(), false, EVAC_AVAILABLE, 0);

    public record Entry(String stamp, String label, String text) {
    }

    public static void write(FriendlyByteBuf buf, CommsView v) {
        buf.writeVarInt(v.kind);
        buf.writeBoolean(v.director);
        buf.writeVarInt(v.alert);
        buf.writeUtf(v.alertBy);
        buf.writeVarInt(v.lockMask);
        buf.writeVarInt(v.cooldown);
        buf.writeBoolean(v.head);
        buf.writeVarInt(v.evacState);
        buf.writeVarInt(v.evacMinutes);
        buf.writeVarInt(v.transcript.size());
        for (Entry e : v.transcript) {
            buf.writeUtf(e.stamp);
            buf.writeUtf(e.label);
            buf.writeUtf(e.text, 1024);
        }
    }

    public static CommsView read(FriendlyByteBuf buf) {
        int kind = buf.readVarInt();
        boolean director = buf.readBoolean();
        int alert = buf.readVarInt();
        String by = buf.readUtf();
        int mask = buf.readVarInt();
        int cooldown = buf.readVarInt();
        boolean head = buf.readBoolean();
        int evacState = buf.readVarInt();
        int evacMinutes = buf.readVarInt();
        int n = buf.readVarInt();
        List<Entry> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) list.add(new Entry(buf.readUtf(), buf.readUtf(), buf.readUtf(1024)));
        return new CommsView(kind, director, alert, by, mask, cooldown, list, head, evacState, evacMinutes);
    }
}
