package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.ButtonConfigData;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ButtonConfigSavePayload(ButtonConfigData data) implements CustomPacketPayload {
    public static final Type<ButtonConfigSavePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "button_config_save"));

    public static final StreamCodec<FriendlyByteBuf, ButtonConfigSavePayload> CODEC =
            ButtonConfigData.CODEC.map(ButtonConfigSavePayload::new, ButtonConfigSavePayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ButtonConfigSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().buttonConfigSave(context, payload.data));
    }
}
