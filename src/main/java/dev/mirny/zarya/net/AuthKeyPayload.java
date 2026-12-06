package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AuthKeyPayload(byte[] clientEphemeral) implements CustomPacketPayload {
    public static final Type<AuthKeyPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "auth_key"));

    public static final StreamCodec<FriendlyByteBuf, AuthKeyPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByteArray(p.clientEphemeral()),
            buf -> new AuthKeyPayload(buf.readByteArray(64)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuthKeyPayload payload, IPayloadContext context) {
        ServerLogic.get().authKey(payload, context);
    }
}
