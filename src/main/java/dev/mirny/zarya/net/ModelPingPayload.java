package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelPingPayload(UUID owner, int id, byte[] data) implements CustomPacketPayload {
    public static final Type<ModelPingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_ping"));

    public static final StreamCodec<FriendlyByteBuf, ModelPingPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.owner);
                buf.writeVarInt(p.id);
                buf.writeByteArray(p.data);
            },
            buf -> {
                UUID owner = buf.readUUID();
                int id = buf.readVarInt();
                byte[] data = buf.readByteArray(ModelLimits.PING_MAX_BYTES);
                return new ModelPingPayload(owner, id, data);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelPingPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().modelPayload(payload));
    }
}
