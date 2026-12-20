package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record IntermissionActionPayload(Action action, String key, int value) implements CustomPacketPayload {
    public enum Action { REFRESH, JOIN, READY, PREF, FALLBACK, CLEAR_PREFS }

    public static final Type<IntermissionActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "intermission_action"));

    public static final StreamCodec<FriendlyByteBuf, IntermissionActionPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeEnum(p.action);
                buf.writeUtf(p.key, 48);
                buf.writeVarInt(p.value);
            },
            buf -> new IntermissionActionPayload(buf.readEnum(Action.class), buf.readUtf(48), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IntermissionActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().intermissionAction(payload, context));
    }
}
