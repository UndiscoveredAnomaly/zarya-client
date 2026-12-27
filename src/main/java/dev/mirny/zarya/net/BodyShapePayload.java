package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BodyShapePayload(int playerId, float eyes, float lean, float scale) implements CustomPacketPayload {
    public static final Type<BodyShapePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "body_shape"));

    public static final StreamCodec<FriendlyByteBuf, BodyShapePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BodyShapePayload::playerId,
            ByteBufCodecs.FLOAT, BodyShapePayload::eyes,
            ByteBufCodecs.FLOAT, BodyShapePayload::lean,
            ByteBufCodecs.FLOAT, BodyShapePayload::scale,
            BodyShapePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BodyShapePayload payload, IPayloadContext context) {
        if (context.flow().isServerbound()) context.enqueueWork(() -> ServerLogic.get().bodyShape(context, payload));
        else context.enqueueWork(() -> ClientLogic.get().bodyShape(payload));
    }
}
