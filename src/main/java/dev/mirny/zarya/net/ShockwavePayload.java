package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ShockwavePayload() implements CustomPacketPayload {
    public static final Type<ShockwavePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "shockwave"));

    public static final StreamCodec<FriendlyByteBuf, ShockwavePayload> CODEC = StreamCodec.unit(new ShockwavePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShockwavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientLogic.get().shockwave();
        });
    }
}
