package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.Grade;
import dev.mirny.zarya.common.ShiftResult;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ShiftEndPayload(ShiftResult result, List<String> crew) implements CustomPacketPayload {
    public static final Type<ShiftEndPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "shift_end"));

    public static final StreamCodec<FriendlyByteBuf, ShiftEndPayload> CODEC = StreamCodec.of(ShiftEndPayload::write, ShiftEndPayload::read);

    private static void write(FriendlyByteBuf buf, ShiftEndPayload p) {
        ShiftResult r = p.result;
        buf.writeVarInt(r.number());
        buf.writeByte(r.grade().ordinal());
        buf.writeLong(r.total());
        buf.writeLong(r.budget());
        buf.writeVarInt(r.lines().size());
        for (ShiftResult.Line line : r.lines()) {
            buf.writeUtf(line.id(), 32);
            buf.writeUtf(line.label(), 64);
            buf.writeLong(line.dollars());
        }
        buf.writeVarInt(p.crew.size());
        for (String name : p.crew) buf.writeUtf(name, 32);
    }

    private static ShiftEndPayload read(FriendlyByteBuf buf) {
        int number = buf.readVarInt();
        Grade grade = Grade.byOrdinal(buf.readByte());
        long total = buf.readLong();
        long budget = buf.readLong();
        int n = Math.min(buf.readVarInt(), 64);
        List<ShiftResult.Line> lines = new ArrayList<>();
        for (int i = 0; i < n; i++) lines.add(new ShiftResult.Line(buf.readUtf(32), buf.readUtf(64), buf.readLong()));
        int c = Math.min(buf.readVarInt(), 256);
        List<String> crew = new ArrayList<>();
        for (int i = 0; i < c; i++) crew.add(buf.readUtf(32));
        return new ShiftEndPayload(new ShiftResult(number, grade, total, budget, lines), crew);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShiftEndPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().shiftEnd(payload.result, payload.crew));
    }
}
