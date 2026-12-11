package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelPingSendPayload(int id, byte[] data) implements CustomPacketPayload {
    public static final Type<ModelPingSendPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_ping_send"));

    public static final StreamCodec<FriendlyByteBuf, ModelPingSendPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.id);
                buf.writeByteArray(p.data);
            },
            buf -> {
                int id = buf.readVarInt();
                byte[] data = buf.readByteArray(ModelLimits.PING_MAX_BYTES);
                return new ModelPingSendPayload(id, data);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelPingSendPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().modelPayload(context, payload));
    }
}
