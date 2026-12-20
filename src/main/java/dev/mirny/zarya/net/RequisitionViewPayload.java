package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.RequisitionView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RequisitionViewPayload(boolean open, RequisitionView view) implements CustomPacketPayload {
    public static final Type<RequisitionViewPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "requisition_view"));

    public static final StreamCodec<FriendlyByteBuf, RequisitionViewPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBoolean(p.open);
        p.view.write(buf);
    }, buf -> new RequisitionViewPayload(buf.readBoolean(), RequisitionView.read(buf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RequisitionViewPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().requisitionView(payload.open, payload.view));
    }
}
