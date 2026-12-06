package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AuthResultPayload(byte[] sealed) implements CustomPacketPayload {
    public static final Type<AuthResultPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "auth_result"));

    public static final StreamCodec<FriendlyByteBuf, AuthResultPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByteArray(p.sealed()),
            buf -> new AuthResultPayload(buf.readByteArray(4096)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuthResultPayload payload, IPayloadContext context) {
        ClientLogic.get().authResult(payload, context);
    }
}
