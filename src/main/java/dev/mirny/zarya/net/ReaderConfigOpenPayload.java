package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.ReaderConfigData;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ReaderConfigOpenPayload(ReaderConfigData data) implements CustomPacketPayload {
    public static final Type<ReaderConfigOpenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "reader_config_open"));

    public static final StreamCodec<FriendlyByteBuf, ReaderConfigOpenPayload> CODEC =
            ReaderConfigData.CODEC.map(ReaderConfigOpenPayload::new, ReaderConfigOpenPayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ReaderConfigOpenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().readerConfig(payload.data));
    }
}
