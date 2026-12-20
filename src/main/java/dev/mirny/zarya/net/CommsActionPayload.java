package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CommsActionPayload(BlockPos pos, Action action, int arg, String text) implements CustomPacketPayload {
    public static final Type<CommsActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "comms_action"));

    public enum Action {
        REFRESH, SET_ALERT, ANNOUNCE, CENTCOM, LOCK, UNLOCK, LIFT_ALL, EVACUATE, RECALL_EVAC,
        ID_NAME, ID_TITLE, ID_AGE, ID_FLAG, ID_TEMPLATE, TRIM_SET,
        REQ_ADD, REQ_CANCEL, REQ_CALL, REQ_SEND
    }

    public static final StreamCodec<FriendlyByteBuf, CommsActionPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBlockPos(p.pos);
        buf.writeEnum(p.action);
        buf.writeVarInt(p.arg);
        buf.writeUtf(p.text, 1024);
    }, buf -> new CommsActionPayload(buf.readBlockPos(), buf.readEnum(Action.class), buf.readVarInt(), buf.readUtf(1024)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CommsActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().commsAction(context, payload));
    }
}
