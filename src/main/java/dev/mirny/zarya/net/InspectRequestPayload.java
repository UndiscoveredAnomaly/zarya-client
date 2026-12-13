package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record InspectRequestPayload(int targetId, boolean full) implements CustomPacketPayload {
    public static final Type<InspectRequestPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "inspect_request"));

    public static final StreamCodec<FriendlyByteBuf, InspectRequestPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, InspectRequestPayload::targetId,
            ByteBufCodecs.BOOL, InspectRequestPayload::full,
            InspectRequestPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InspectRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().inspectRequest(context, payload.targetId, payload.full));
    }
}
