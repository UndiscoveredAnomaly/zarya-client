package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ZoneSelectionPayload(String dimension, BlockPos a, BlockPos b) implements CustomPacketPayload {
    public static final Type<ZoneSelectionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "zone_selection"));

    public static final StreamCodec<FriendlyByteBuf, ZoneSelectionPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.dimension);
                buf.writeBoolean(p.a != null);
                if (p.a != null) buf.writeBlockPos(p.a);
                buf.writeBoolean(p.b != null);
                if (p.b != null) buf.writeBlockPos(p.b);
            },
            buf -> {
                String dimension = buf.readUtf();
                BlockPos a = buf.readBoolean() ? buf.readBlockPos() : null;
                BlockPos b = buf.readBoolean() ? buf.readBlockPos() : null;
                return new ZoneSelectionPayload(dimension, a, b);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ZoneSelectionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().zoneSelection(payload.dimension, payload.a, payload.b));
    }
}
