package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.ReaderConfigData;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ReaderConfigSavePayload(ReaderConfigData data) implements CustomPacketPayload {
    public static final Type<ReaderConfigSavePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "reader_config_save"));

    public static final StreamCodec<FriendlyByteBuf, ReaderConfigSavePayload> CODEC =
            ReaderConfigData.CODEC.map(ReaderConfigSavePayload::new, ReaderConfigSavePayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ReaderConfigSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().readerConfigSave(context, payload.data));
    }
}
