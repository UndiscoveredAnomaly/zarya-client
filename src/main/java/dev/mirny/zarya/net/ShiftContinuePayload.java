package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ShiftContinuePayload() implements CustomPacketPayload {
    public static final Type<ShiftContinuePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "shift_continue"));

    public static final StreamCodec<FriendlyByteBuf, ShiftContinuePayload> CODEC = StreamCodec.of((buf, p) -> {
    }, buf -> new ShiftContinuePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShiftContinuePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().shiftContinue(context));
    }
}
