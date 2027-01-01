package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BodyStatePayload(boolean lying, boolean helpless, boolean unconscious, boolean carrying) implements CustomPacketPayload {
    public static final Type<BodyStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "body_state"));

    public static final StreamCodec<FriendlyByteBuf, BodyStatePayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.lying);
                buf.writeBoolean(p.helpless);
                buf.writeBoolean(p.unconscious);
                buf.writeBoolean(p.carrying);
            },
            buf -> new BodyStatePayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BodyStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().bodyState(payload.lying, payload.helpless, payload.carrying));
    }
}
