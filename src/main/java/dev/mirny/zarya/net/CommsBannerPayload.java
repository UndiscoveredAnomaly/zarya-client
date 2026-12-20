package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CommsBannerPayload(boolean alert, int rgb, String label, String sub, String text, int ticks) implements CustomPacketPayload {
    public static final Type<CommsBannerPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "comms_banner"));

    public static final StreamCodec<FriendlyByteBuf, CommsBannerPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBoolean(p.alert);
        buf.writeInt(p.rgb);
        buf.writeUtf(p.label);
        buf.writeUtf(p.sub);
        buf.writeUtf(p.text, 1024);
        buf.writeVarInt(p.ticks);
    }, buf -> new CommsBannerPayload(buf.readBoolean(), buf.readInt(), buf.readUtf(), buf.readUtf(), buf.readUtf(1024), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CommsBannerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().commsBanner(payload));
    }
}
