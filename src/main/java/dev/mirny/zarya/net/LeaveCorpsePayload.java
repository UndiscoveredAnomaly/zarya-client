package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LeaveCorpsePayload() implements CustomPacketPayload {
    public static final Type<LeaveCorpsePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "leave_corpse"));

    public static final StreamCodec<FriendlyByteBuf, LeaveCorpsePayload> CODEC = StreamCodec.unit(new LeaveCorpsePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(LeaveCorpsePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().leaveCorpse(context));
    }
}
