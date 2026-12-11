package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelRequestPayload(UUID owner, String hash) implements CustomPacketPayload {
    public static final Type<ModelRequestPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_request"));

    public static final StreamCodec<FriendlyByteBuf, ModelRequestPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.owner);
                buf.writeUtf(p.hash, ModelLimits.HASH_LENGTH);
            },
            buf -> {
                UUID owner = buf.readUUID();
                String hash = buf.readUtf(ModelLimits.HASH_LENGTH);
                return new ModelRequestPayload(owner, hash);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().modelPayload(context, payload));
    }
}
