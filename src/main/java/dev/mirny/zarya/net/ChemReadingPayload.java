package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ChemReading;
import dev.mirny.zarya.common.ClientLogic;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChemReadingPayload(ChemReading reading) implements CustomPacketPayload {
    public static final Type<ChemReadingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chem_reading"));
    public static final StreamCodec<FriendlyByteBuf, ChemReadingPayload> CODEC = StreamCodec.of(ChemReadingPayload::write, ChemReadingPayload::read);

    private static void rows(FriendlyByteBuf buf, List<ChemReading.Row> rows) {
        buf.writeCollection(rows, (b, r) -> {
            b.writeUtf(r.name());
            b.writeInt(r.color());
            b.writeDouble(r.units());
            b.writeBoolean(r.overdosing());
        });
    }

    private static List<ChemReading.Row> rows(FriendlyByteBuf buf) {
        return buf.readList(b -> new ChemReading.Row(b.readUtf(), b.readInt(), b.readDouble(), b.readBoolean()));
    }

    private static void write(FriendlyByteBuf buf, ChemReadingPayload payload) {
        ChemReading r = payload.reading;
        buf.writeUtf(r.name());
        buf.writeUtf(r.time());
        buf.writeBoolean(r.dead());
        rows(buf, r.blood());
        rows(buf, r.stomach());
        rows(buf, r.skin());
        buf.writeCollection(r.withdrawal(), FriendlyByteBuf::writeUtf);
    }

    private static ChemReadingPayload read(FriendlyByteBuf buf) {
        return new ChemReadingPayload(new ChemReading(buf.readUtf(), buf.readUtf(), buf.readBoolean(), rows(buf), rows(buf), rows(buf), buf.readList(FriendlyByteBuf::readUtf)));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChemReadingPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().chemReading(payload.reading));
    }
}
