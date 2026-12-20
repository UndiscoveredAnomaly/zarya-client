package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.tablet.TabletKind;
import dev.mirny.zarya.tablet.TabletView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TabletViewPayload(TabletKind kind, TabletView view) implements CustomPacketPayload {
    public static final Type<TabletViewPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "tablet_view"));

    public static final StreamCodec<FriendlyByteBuf, TabletViewPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeEnum(p.kind);
        TabletView.write(buf, p.view);
    }, buf -> new TabletViewPayload(buf.readEnum(TabletKind.class), TabletView.read(buf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TabletViewPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().tabletView(payload.kind, payload.view));
    }
}
