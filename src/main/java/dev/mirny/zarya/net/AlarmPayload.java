package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AlarmPayload(List<String> active) implements CustomPacketPayload {
    public static final Type<AlarmPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "alarms"));

    public static final StreamCodec<FriendlyByteBuf, AlarmPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeCollection(p.active, FriendlyByteBuf::writeUtf),
            buf -> new AlarmPayload(buf.readList(FriendlyByteBuf::readUtf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AlarmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().alarms(payload.active));
    }
}
