package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CyclotronDosePayload(float dose, float shake) implements CustomPacketPayload {
    public static final Type<CyclotronDosePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "cyclotron_dose"));

    public static final StreamCodec<FriendlyByteBuf, CyclotronDosePayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeFloat(p.dose);
                buf.writeFloat(p.shake);
            },
            buf -> new CyclotronDosePayload(buf.readFloat(), buf.readFloat()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CyclotronDosePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().cyclotronDose(payload.dose, payload.shake));
    }
}
