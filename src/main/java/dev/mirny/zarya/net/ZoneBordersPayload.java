package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ZoneBordersPayload(String filter) implements CustomPacketPayload {
    public static final String OFF = "";
    public static final String ALL = "*";

    public static final Type<ZoneBordersPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "zone_borders"));

    public static final StreamCodec<FriendlyByteBuf, ZoneBordersPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeUtf(p.filter),
            buf -> new ZoneBordersPayload(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ZoneBordersPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().zoneBorders(payload.filter));
    }
}
