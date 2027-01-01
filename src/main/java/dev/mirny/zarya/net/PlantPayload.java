package dev.mirny.zarya.net;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.PlantChange;
import dev.mirny.zarya.common.PlantView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PlantPayload(PlantChange change) implements CustomPacketPayload {
    public static final Type<PlantPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "plant"));
    public static final StreamCodec<FriendlyByteBuf, PlantPayload> CODEC = StreamCodec.of(PlantPayload::write, PlantPayload::read);
    private static void write(FriendlyByteBuf buf, PlantPayload payload) {
        PlantChange p = payload.change;
        buf.writeBoolean(p.full());
        buf.writeByte(p.at().length);
        for (int i = 0; i < p.at().length; i++) {
            buf.writeByte(p.at()[i]);
            buf.writeFloat(p.values()[i]);
        }
        buf.writeByte(p.controlAt().length);
        for (int i = 0; i < p.controlAt().length; i++) {
            buf.writeByte(p.controlAt()[i]);
            buf.writeByte(p.controls()[i]);
        }
        buf.writeLong(p.flags());
        buf.writeByte(p.firstTrip());
        buf.writeVarInt(p.testing());
        buf.writeLongArray(p.alarms());
        buf.writeLongArray(p.acked());
        buf.writeLongArray(p.silenced());
        buf.writeLongArray(p.blocked());
    }

    private static PlantPayload read(FriendlyByteBuf buf) {
        boolean full = buf.readBoolean();
        int[] at = new int[buf.readUnsignedByte()];
        float[] values = new float[at.length];
        for (int i = 0; i < at.length; i++) {
            at[i] = buf.readUnsignedByte();
            values[i] = buf.readFloat();
        }
        int[] controlAt = new int[buf.readUnsignedByte()];
        byte[] controls = new byte[controlAt.length];
        for (int i = 0; i < controlAt.length; i++) {
            controlAt[i] = buf.readUnsignedByte();
            controls[i] = buf.readByte();
        }
        return new PlantPayload(new PlantChange(full, at, values, controlAt, controls, buf.readLong(), buf.readByte(), buf.readVarInt(), buf.readLongArray(), buf.readLongArray(),
                buf.readLongArray(), buf.readLongArray()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlantPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientPlant.set(payload.change.onto(payload.change.full() ? PlantView.EMPTY : ClientPlant.get())));
    }
}
