package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.SuitSensors;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SuitSensorsPayload(SuitSensors mode) implements CustomPacketPayload {
    public static final Type<SuitSensorsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "suit_sensors"));
    public static final StreamCodec<FriendlyByteBuf, SuitSensorsPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeEnum(payload.mode), buf -> new SuitSensorsPayload(buf.readEnum(SuitSensors.class)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SuitSensorsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) ServerLogic.get().suitSensors(player, payload.mode);
            else ClientLogic.get().suitSensors(payload.mode);
        });
    }
}
