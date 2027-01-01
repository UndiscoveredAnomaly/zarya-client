package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DrapePayload(int patient, int part, String procedure, boolean drape) implements CustomPacketPayload {
    public static final Type<DrapePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "drape"));
    public static final StreamCodec<FriendlyByteBuf, DrapePayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeVarInt(p.patient);
        buf.writeVarInt(p.part);
        buf.writeUtf(p.procedure, 64);
        buf.writeBoolean(p.drape);
    }, buf -> new DrapePayload(buf.readVarInt(), buf.readVarInt(), buf.readUtf(64), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DrapePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().drape(context, payload));
    }
}
