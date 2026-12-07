package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ShiftPayload(int number, double remaining, boolean running, boolean quotaMet) implements CustomPacketPayload {
    public static final Type<ShiftPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "shift"));

    public static final StreamCodec<FriendlyByteBuf, ShiftPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.number);
                buf.writeDouble(p.remaining);
                buf.writeBoolean(p.running);
                buf.writeBoolean(p.quotaMet);
            },
            buf -> new ShiftPayload(buf.readVarInt(), buf.readDouble(), buf.readBoolean(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShiftPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().shift(payload.number, payload.remaining, payload.running, payload.quotaMet));
    }
}
