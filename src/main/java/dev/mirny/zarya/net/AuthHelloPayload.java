package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AuthHelloPayload(byte[] ephemeral, byte[] nonce, byte[] signature) implements CustomPacketPayload {
    public static final Type<AuthHelloPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "auth_hello"));

    public static final StreamCodec<FriendlyByteBuf, AuthHelloPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByteArray(p.ephemeral());
                buf.writeByteArray(p.nonce());
                buf.writeByteArray(p.signature());
            },
            buf -> new AuthHelloPayload(buf.readByteArray(64), buf.readByteArray(64), buf.readByteArray(96)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuthHelloPayload payload, IPayloadContext context) {
        ClientLogic.get().authHello(payload, context);
    }
}
