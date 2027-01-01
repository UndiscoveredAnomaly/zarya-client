package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChemBurstPayload(Kind kind, double x, double y, double z, float size, int color) implements CustomPacketPayload {
    public enum Kind {
        BLAST, FIZZ, FLASH, PUSH, PULL, SHOCKWAVE, SPRAY
    }

    public static final Type<ChemBurstPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chem_burst"));

    public static final StreamCodec<FriendlyByteBuf, ChemBurstPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeEnum(p.kind);
        buf.writeDouble(p.x);
        buf.writeDouble(p.y);
        buf.writeDouble(p.z);
        buf.writeFloat(p.size);
        buf.writeInt(p.color);
    }, buf -> new ChemBurstPayload(buf.readEnum(Kind.class), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChemBurstPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().chemBurst(payload));
    }
}
