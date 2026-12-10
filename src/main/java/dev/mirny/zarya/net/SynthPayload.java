package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.SynthView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SynthPayload(SynthView view) implements CustomPacketPayload {
    public static final Type<SynthPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "synth"));

    public static final StreamCodec<FriendlyByteBuf, SynthPayload> CODEC = StreamCodec.of(SynthPayload::write, SynthPayload::read);

    private static void write(FriendlyByteBuf buf, SynthPayload p) {
        SynthView v = p.view;
        buf.writeVarInt(v.stage());
        buf.writeFloat((float) v.stageTime());
        buf.writeFloat((float) v.door());
        buf.writeBoolean(v.qcc());
        buf.writeBoolean(v.qpu());
        buf.writeVarInt(v.power());
        buf.writeBoolean(v.powered());
        buf.writeBoolean(v.occupied());
        buf.writeVarInt(v.layers());
        buf.writeFloat((float) v.pass());
        buf.writeFloat((float) v.ringY());
        buf.writeFloat((float) v.flaps());
        buf.writeFloat((float) v.tilt());
        buf.writeFloat((float) v.heat());
        buf.writeBoolean(v.overheat());
        buf.writeBoolean(v.dwelling());
        buf.writeFloat((float) v.needle());
        buf.writeFloat((float) v.window());
        buf.writeVarInt(v.flash());
        buf.writeFloat((float) v.flashAge());
        buf.writeLong(v.filled());
        buf.writeLong(v.red());
        buf.writeVarInt(v.cursor());
        buf.writeFloat((float) v.temp());
        buf.writeFloat((float) v.target());
        buf.writeFloat((float) v.band());
        buf.writeFloat((float) v.soak());
        buf.writeBoolean(v.vented());
        buf.writeFloat((float) v.gas());
        buf.writeBoolean(v.quenchReady());
        buf.writeBoolean(v.quenchA());
        buf.writeBoolean(v.quenchB());
        buf.writeFloat((float) v.pulse());
        buf.writeFloat((float) v.spread());
    }

    private static SynthPayload read(FriendlyByteBuf buf) {
        return new SynthPayload(new SynthView(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean(),
                buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean(), buf.readFloat(), buf.readFloat(), buf.readVarInt(),
                buf.readFloat(), buf.readLong(), buf.readLong(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readBoolean(), buf.readFloat(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                buf.readFloat(), buf.readFloat()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SynthPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().synth(payload.view));
    }
}
