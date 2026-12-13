package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.InspectData;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record InspectReplyPayload(InspectData data) implements CustomPacketPayload {
    public static final Type<InspectReplyPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "inspect_reply"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, InspectReplyPayload> CODEC =
            InspectData.STREAM_CODEC.map(InspectReplyPayload::new, InspectReplyPayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InspectReplyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().inspectReply(payload.data));
    }
}
