package dev.mirny.zarya.tablet;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record TabletView(Result result, String name, String job, int alert, String alertBy, int lockMask, int cooldown,
                         List<String[]> history, int evacState, int evacMinutes, boolean voteOpen, int votesYes, int votesNo,
                         int voteLeft, List<String[]> crew, List<String[]> slots, int online) {
    public enum Result { NONE, NO_ID, DENIED, ACCEPTED }

    public static final TabletView EMPTY = new TabletView(Result.NONE, "", "", 0, "", 0, 0, List.of(), 0, 0, false, 0, 0, 0, List.of(), List.of(), 0);

    public static TabletView refusal(Result result, String name, String job) {
        return new TabletView(result, name, job, 0, "", 0, 0, List.of(), 0, 0, false, 0, 0, 0, List.of(), List.of(), 0);
    }

    private static void writeRows(FriendlyByteBuf buf, List<String[]> rows) {
        buf.writeVarInt(rows.size());
        for (String[] row : rows) {
            buf.writeVarInt(row.length);
            for (String cell : row) buf.writeUtf(cell, 512);
        }
    }

    private static List<String[]> readRows(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<String[]> rows = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String[] row = new String[buf.readVarInt()];
            for (int c = 0; c < row.length; c++) row[c] = buf.readUtf(512);
            rows.add(row);
        }
        return rows;
    }

    public static void write(FriendlyByteBuf buf, TabletView v) {
        buf.writeEnum(v.result);
        buf.writeUtf(v.name);
        buf.writeUtf(v.job);
        buf.writeVarInt(v.alert);
        buf.writeUtf(v.alertBy);
        buf.writeVarInt(v.lockMask);
        buf.writeVarInt(v.cooldown);
        writeRows(buf, v.history);
        buf.writeVarInt(v.evacState);
        buf.writeVarInt(v.evacMinutes);
        buf.writeBoolean(v.voteOpen);
        buf.writeVarInt(v.votesYes);
        buf.writeVarInt(v.votesNo);
        buf.writeVarInt(v.voteLeft);
        writeRows(buf, v.crew);
        writeRows(buf, v.slots);
        buf.writeVarInt(v.online);
    }

    public static TabletView read(FriendlyByteBuf buf) {
        return new TabletView(buf.readEnum(Result.class), buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readUtf(), buf.readVarInt(),
                buf.readVarInt(), readRows(buf), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), readRows(buf), readRows(buf), buf.readVarInt());
    }
}
