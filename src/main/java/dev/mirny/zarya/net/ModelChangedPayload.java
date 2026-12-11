package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelChangedPayload(ModelEntry entry) implements CustomPacketPayload {
    public static final Type<ModelChangedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_changed"));

    public static final StreamCodec<FriendlyByteBuf, ModelChangedPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                p.entry.write(buf);
            },
            buf -> {
                return new ModelChangedPayload(ModelEntry.read(buf));
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelChangedPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().modelPayload(payload));
    }
}
