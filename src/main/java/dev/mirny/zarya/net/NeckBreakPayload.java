package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record NeckBreakPayload(int holderId, int victimId) implements CustomPacketPayload {
    public static final Type<NeckBreakPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "neck_break"));

    public static final StreamCodec<FriendlyByteBuf, NeckBreakPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NeckBreakPayload::holderId,
            ByteBufCodecs.VAR_INT, NeckBreakPayload::victimId,
            NeckBreakPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(NeckBreakPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().neckBreak(payload.holderId, payload.victimId));
    }
}
