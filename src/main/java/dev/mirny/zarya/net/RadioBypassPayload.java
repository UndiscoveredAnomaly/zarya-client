package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RadioBypassPayload(boolean on) implements CustomPacketPayload {
    public static final Type<RadioBypassPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "radio_bypass"));
    public static final StreamCodec<FriendlyByteBuf, RadioBypassPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RadioBypassPayload::on,
            RadioBypassPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RadioBypassPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().radioBypass(payload.on));
    }
}
