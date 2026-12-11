package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelChunkPayload(byte kind, int transfer, int total, int offset, String name, byte[] data) implements CustomPacketPayload {
    public static final Type<ModelChunkPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_chunk"));

    public static final StreamCodec<FriendlyByteBuf, ModelChunkPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByte(p.kind);
                buf.writeVarInt(p.transfer);
                buf.writeVarInt(p.total);
                buf.writeVarInt(p.offset);
                buf.writeUtf(p.name, ModelLimits.MAX_NAME);
                buf.writeByteArray(p.data);
            },
            buf -> {
                byte kind = buf.readByte();
                int transfer = buf.readVarInt();
                int total = buf.readVarInt();
                int offset = buf.readVarInt();
                String name = buf.readUtf(ModelLimits.MAX_NAME);
                byte[] data = buf.readByteArray(ModelLimits.CHUNK_SIZE);
                return new ModelChunkPayload(kind, transfer, total, offset, name, data);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelChunkPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().modelPayload(context, payload));
    }
}
