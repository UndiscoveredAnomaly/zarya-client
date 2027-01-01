package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.VitalsReading;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record VitalsPayload(VitalsReading reading) implements CustomPacketPayload {
    public static final Type<VitalsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "vitals"));
    public static final StreamCodec<FriendlyByteBuf, VitalsPayload> CODEC = StreamCodec.of(VitalsPayload::write, VitalsPayload::read);

    private static void write(FriendlyByteBuf buf, VitalsPayload payload) {
        VitalsReading r = payload.reading;
        buf.writeUtf(r.name());
        buf.writeUtf(r.time());
        buf.writeVarInt(r.percent());
        buf.writeBoolean(r.dead());
        buf.writeBoolean(r.arrest());
        buf.writeUtf(r.diedAt());
        buf.writeUtf(r.diedAgo());
        buf.writeVarInt(r.brain());
        buf.writeVarInt(r.brute());
        buf.writeVarInt(r.burn());
        buf.writeVarInt(r.toxin());
        buf.writeVarInt(r.suffocation());
        buf.writeCollection(r.parts(), (b, p) -> {
            b.writeUtf(p.name());
            b.writeVarInt(p.brute());
            b.writeVarInt(p.burn());
            b.writeVarInt(p.toxin());
            b.writeVarInt(p.suffocation());
            b.writeCollection(p.wounds(), (c, w) -> {
                c.writeUtf(w.name());
                c.writeVarInt(w.severity());
                c.writeUtf(w.severityLabel());
                c.writeUtf(w.treatment());
            });
        });
        buf.writeCollection(r.organs(), (b, o) -> {
            b.writeUtf(o.name());
            b.writeUtf(o.condition());
            b.writeVarInt(o.damage());
        });
        buf.writeVarInt(r.bloodPercent());
        buf.writeVarInt(r.bloodVolume());
        buf.writeVarInt(r.bloodNormal());
        buf.writeUtf(r.bloodLabel());
        buf.writeDouble(r.dose());
        buf.writeBoolean(r.irradiated());
        buf.writeCollection(r.traumas(), (b, t) -> b.writeUtf(t));
    }

    private static VitalsPayload read(FriendlyByteBuf buf) {
        return new VitalsPayload(new VitalsReading(buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(),
                buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readList(b -> new VitalsReading.Part(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                        b.readList(c -> new VitalsReading.Wound(c.readUtf(), c.readVarInt(), c.readUtf(), c.readUtf())))),
                buf.readList(b -> new VitalsReading.Organ(b.readUtf(), b.readUtf(), b.readVarInt())),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(), buf.readDouble(), buf.readBoolean(), buf.readList(b -> b.readUtf())));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(VitalsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().vitals(payload.reading));
    }
}
