package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelDataPayload(UUID owner, String hash, byte[] data) implements CustomPacketPayload {
    public static final Type<ModelDataPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_data"));

    public static final StreamCodec<FriendlyByteBuf, ModelDataPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.owner);
                buf.writeUtf(p.hash, ModelLimits.HASH_LENGTH);
                buf.writeByteArray(p.data);
            },
            buf -> {
                UUID owner = buf.readUUID();
                String hash = buf.readUtf(ModelLimits.HASH_LENGTH);
                byte[] data = buf.readByteArray(ModelLimits.MAX_DATA_PAYLOAD);
                return new ModelDataPayload(owner, hash, data);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelDataPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().modelPayload(payload));
    }
}
