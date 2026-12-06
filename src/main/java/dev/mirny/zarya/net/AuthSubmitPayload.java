package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AuthSubmitPayload(byte[] sealed) implements CustomPacketPayload {
    public static final Type<AuthSubmitPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "auth_submit"));

    public static final StreamCodec<FriendlyByteBuf, AuthSubmitPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByteArray(p.sealed()),
            buf -> new AuthSubmitPayload(buf.readByteArray(4096)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuthSubmitPayload payload, IPayloadContext context) {
        ServerLogic.get().authSubmit(payload, context);
    }
}
