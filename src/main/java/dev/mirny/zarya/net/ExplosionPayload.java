package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.ExplosionSize;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExplosionPayload(double x, double y, double z, ExplosionSize size, float look, int color) implements CustomPacketPayload {
    public static final int NO_LIQUID = -1;
    public static final Type<ExplosionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "explosion"));

    public static final StreamCodec<FriendlyByteBuf, ExplosionPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeDouble(p.x);
                buf.writeDouble(p.y);
                buf.writeDouble(p.z);
                buf.writeVarInt(p.size.devastation());
                buf.writeVarInt(p.size.heavy());
                buf.writeVarInt(p.size.light());
                buf.writeFloat(p.look);
                buf.writeInt(p.color);
            },
            buf -> new ExplosionPayload(buf.readDouble(), buf.readDouble(), buf.readDouble(), new ExplosionSize(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()), buf.readFloat(), buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ExplosionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().explosion(payload));
    }
}
