package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SealPayload(byte[] state) implements CustomPacketPayload {
    public static final Type<SealPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "seal"));

    public static final StreamCodec<FriendlyByteBuf, SealPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeByteArray(p.state), buf -> new SealPayload(buf.readByteArray(64)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SealPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().seal(payload.state));
    }
}
