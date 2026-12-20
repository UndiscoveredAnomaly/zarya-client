package dev.mirny.zarya.common;

import net.minecraft.network.FriendlyByteBuf;

public record RequisitionView(int lift, int seconds, long budget, int[] lineItems, int[] lineCounts, int total, boolean canCall, boolean canSend, String message) {
    public static final RequisitionView EMPTY = new RequisitionView(0, 0, 0, new int[0], new int[0], 0, false, false, "");

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(lift);
        buf.writeVarInt(seconds);
        buf.writeVarLong(budget);
        buf.writeVarIntArray(lineItems);
        buf.writeVarIntArray(lineCounts);
        buf.writeVarInt(total);
        buf.writeBoolean(canCall);
        buf.writeBoolean(canSend);
        buf.writeUtf(message, 256);
    }

    public static RequisitionView read(FriendlyByteBuf buf) {
        return new RequisitionView(buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarIntArray(), buf.readVarIntArray(),
                buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readUtf(256));
    }
}
