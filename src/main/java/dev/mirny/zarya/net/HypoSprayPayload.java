package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HypoSprayPayload() implements CustomPacketPayload {
    public static final Type<HypoSprayPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "hypo_spray"));
    public static final StreamCodec<FriendlyByteBuf, HypoSprayPayload> CODEC = StreamCodec.unit(new HypoSprayPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HypoSprayPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().hypoUse(context.player(), false));
    }
}
