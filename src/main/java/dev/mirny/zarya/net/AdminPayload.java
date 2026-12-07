package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.AdminView;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AdminPayload(AdminView view) implements CustomPacketPayload {
    public static final Type<AdminPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "admin"));

    public static final StreamCodec<FriendlyByteBuf, AdminPayload> CODEC = StreamCodec.of(AdminPayload::write, AdminPayload::read);

    private static void write(FriendlyByteBuf buf, AdminPayload p) {
        AdminView v = p.view;
        buf.writeVarInt(v.shift());
        buf.writeDouble(v.elapsed());
        buf.writeDouble(v.quota());
        buf.writeDouble(v.delivered());
        buf.writeDouble(v.demandMw());
        buf.writeDouble(v.demandLeft());
        buf.writeVarInt(v.period() + 1);
        buf.writeVarInt(v.periods());
        buf.writeLong(v.budget());
        buf.writeVarInt(v.upgrades());
        buf.writeVarInt(v.cursor());
        buf.writeBoolean(v.armed());
        buf.writeBoolean(v.closed());
        buf.writeVarInt(v.startupCode());
        buf.writeVarInt(v.maintenanceCode());
        buf.writeVarInt(v.shutdownCode());
        buf.writeVarInt(v.purges());
        buf.writeVarInt(v.codeSaves());
        buf.writeDouble(v.sinceIncident());
        buf.writeBoolean(v.transformerBroken());
        buf.writeVarInt(v.capacitors());
        buf.writeVarInt(v.crew());
    }

    private static AdminPayload read(FriendlyByteBuf buf) {
        return new AdminPayload(new AdminView(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readVarInt() - 1, buf.readVarInt(), buf.readLong(), buf.readVarInt(),
                buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AdminPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().admin(payload.view));
    }
}
