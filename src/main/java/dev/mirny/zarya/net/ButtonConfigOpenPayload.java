package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.ButtonConfigData;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ButtonConfigOpenPayload(ButtonConfigData data) implements CustomPacketPayload {
    public static final Type<ButtonConfigOpenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "button_config_open"));

    public static final StreamCodec<FriendlyByteBuf, ButtonConfigOpenPayload> CODEC =
            ButtonConfigData.CODEC.map(ButtonConfigOpenPayload::new, ButtonConfigOpenPayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ButtonConfigOpenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().buttonConfig(payload.data));
    }
}
