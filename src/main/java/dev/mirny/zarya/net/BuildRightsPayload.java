package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BuildRightsPayload(boolean allowed) implements CustomPacketPayload {
    public static final Type<BuildRightsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "build_rights"));

    public static final StreamCodec<FriendlyByteBuf, BuildRightsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, BuildRightsPayload::allowed,
            BuildRightsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BuildRightsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().buildRights(payload.allowed));
    }
}
