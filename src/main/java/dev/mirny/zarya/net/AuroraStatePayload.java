package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AuroraStatePayload(boolean active) implements CustomPacketPayload {
    public static final Type<AuroraStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "aurora_state"));

    public static final StreamCodec<FriendlyByteBuf, AuroraStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, AuroraStatePayload::active,
            AuroraStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AuroraStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().auroraState(payload.active));
    }
}
