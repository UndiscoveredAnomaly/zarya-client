package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.CrewRow;
import dev.mirny.zarya.common.SuitSensors;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CrewMonitorPayload(boolean portable, int self, List<CrewRow> rows) implements CustomPacketPayload {
    public static final Type<CrewMonitorPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "crew_monitor"));
    public static final StreamCodec<FriendlyByteBuf, CrewMonitorPayload> CODEC = StreamCodec.of(CrewMonitorPayload::write, CrewMonitorPayload::read);

    private static void write(FriendlyByteBuf buf, CrewMonitorPayload payload) {
        buf.writeBoolean(payload.portable);
        buf.writeVarInt(payload.self);
        buf.writeCollection(payload.rows, (b, row) -> {
            b.writeVarInt(row.id());
            b.writeUtf(row.name());
            b.writeUtf(row.job());
            b.writeEnum(row.mode());
            b.writeFloat(row.health());
            b.writeUtf(row.state());
            b.writeBoolean(row.stopped());
            b.writeCollection(row.damage(), FriendlyByteBuf::writeVarInt);
            b.writeUtf(row.zone());
            b.writeDouble(row.x());
            b.writeDouble(row.y());
            b.writeDouble(row.z());
        });
    }

    private static CrewMonitorPayload read(FriendlyByteBuf buf) {
        return new CrewMonitorPayload(buf.readBoolean(), buf.readVarInt(), buf.readList(b -> new CrewRow(b.readVarInt(), b.readUtf(), b.readUtf(), b.readEnum(SuitSensors.class),
                b.readFloat(), b.readUtf(), b.readBoolean(), b.readList(FriendlyByteBuf::readVarInt), b.readUtf(), b.readDouble(), b.readDouble(), b.readDouble())));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CrewMonitorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().crewMonitor(payload.portable, payload.self, payload.rows));
    }
}
