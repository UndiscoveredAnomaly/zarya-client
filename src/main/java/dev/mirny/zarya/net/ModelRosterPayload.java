package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.*;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ModelRosterPayload(java.util.List<ModelEntry> entries) implements CustomPacketPayload {
    public static final Type<ModelRosterPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "model_roster"));

    public static final StreamCodec<FriendlyByteBuf, ModelRosterPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entries.size());
                for (ModelEntry entry : p.entries) entry.write(buf);
            },
            buf -> {
                int count = buf.readVarInt();
                java.util.List<ModelEntry> entries = new java.util.ArrayList<>();
                for (int i = 0; i < count; i++) entries.add(ModelEntry.read(buf));
                return new ModelRosterPayload(entries);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ModelRosterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().modelPayload(payload));
    }
}
