package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ScreenEffectsPayload(boolean rainbow, boolean jitters, boolean drowsy, boolean grey, boolean denial, boolean illiterate) implements CustomPacketPayload {
    public static final ScreenEffectsPayload NONE = new ScreenEffectsPayload(false, false, false, false, false, false);
    public static final Type<ScreenEffectsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "screen_effects"));

    public static final StreamCodec<FriendlyByteBuf, ScreenEffectsPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.rainbow);
                buf.writeBoolean(p.jitters);
                buf.writeBoolean(p.drowsy);
                buf.writeBoolean(p.grey);
                buf.writeBoolean(p.denial);
                buf.writeBoolean(p.illiterate);
            },
            buf -> new ScreenEffectsPayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ScreenEffectsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().screenEffects(payload));
    }
}
