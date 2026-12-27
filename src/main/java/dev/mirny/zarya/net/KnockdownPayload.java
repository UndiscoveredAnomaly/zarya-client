package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record KnockdownPayload(int ticks) implements CustomPacketPayload {
    public static final Type<KnockdownPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "knockdown"));

    public static final StreamCodec<FriendlyByteBuf, KnockdownPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, KnockdownPayload::ticks,
            KnockdownPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(KnockdownPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().knockdown(payload.ticks));
    }
}
