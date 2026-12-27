package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GrabActionPayload(int action, int targetId) implements CustomPacketPayload {
    public static final int GRAB = 0;
    public static final int SNAP = 1;
    public static final int THROW = 2;

    public static final Type<GrabActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "grab_action"));

    public static final StreamCodec<FriendlyByteBuf, GrabActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GrabActionPayload::action,
            ByteBufCodecs.VAR_INT, GrabActionPayload::targetId,
            GrabActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GrabActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().grabAction(context, payload.action, payload.targetId));
    }
}
