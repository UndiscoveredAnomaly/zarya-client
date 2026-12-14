package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record IntercomSpeakPayload() implements CustomPacketPayload {
    public static final Type<IntercomSpeakPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "intercom_speak"));
    public static final StreamCodec<io.netty.buffer.ByteBuf, IntercomSpeakPayload> CODEC = StreamCodec.unit(new IntercomSpeakPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IntercomSpeakPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().intercomSpeak());
    }
}
