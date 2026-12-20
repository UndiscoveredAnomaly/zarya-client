package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.comms.CommsView;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CommsViewPayload(BlockPos pos, boolean open, CommsView view) implements CustomPacketPayload {
    public static final Type<CommsViewPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "comms_view"));

    public static final StreamCodec<FriendlyByteBuf, CommsViewPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBlockPos(p.pos);
        buf.writeBoolean(p.open);
        CommsView.write(buf, p.view);
    }, buf -> new CommsViewPayload(buf.readBlockPos(), buf.readBoolean(), CommsView.read(buf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CommsViewPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().commsView(payload.pos, payload.open, payload.view));
    }
}
