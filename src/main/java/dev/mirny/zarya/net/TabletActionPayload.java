package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.tablet.TabletKind;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TabletActionPayload(TabletKind kind, Action action, String text) implements CustomPacketPayload {
    public static final Type<TabletActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "tablet_action"));

    public enum Action { POWER_ON, REFRESH, ANNOUNCE }

    public static final StreamCodec<FriendlyByteBuf, TabletActionPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeEnum(p.kind);
        buf.writeEnum(p.action);
        buf.writeUtf(p.text, 1024);
    }, buf -> new TabletActionPayload(buf.readEnum(TabletKind.class), buf.readEnum(Action.class), buf.readUtf(1024)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TabletActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().tabletAction(context, payload));
    }
}
