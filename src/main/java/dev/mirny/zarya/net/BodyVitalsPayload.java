package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.BodyVitals;
import dev.mirny.zarya.common.ClientLogic;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BodyVitalsPayload(BodyVitals vitals) implements CustomPacketPayload {
    public static final Type<BodyVitalsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "body_vitals"));
    public static final StreamCodec<FriendlyByteBuf, BodyVitalsPayload> CODEC = StreamCodec.of(BodyVitalsPayload::write, BodyVitalsPayload::read);

    private static void floats(FriendlyByteBuf buf, List<Float> values) {
        buf.writeCollection(values, FriendlyByteBuf::writeFloat);
    }

    private static List<Float> floats(FriendlyByteBuf buf) {
        return buf.readList(FriendlyByteBuf::readFloat);
    }

    private static void write(FriendlyByteBuf buf, BodyVitalsPayload payload) {
        BodyVitals v = payload.vitals;
        buf.writeUUID(v.owner());
        buf.writeUtf(v.state());
        buf.writeBoolean(v.unconscious());
        buf.writeBoolean(v.lying());
        buf.writeBoolean(v.heartStopped());
        buf.writeBoolean(v.irradiated());
        buf.writeFloat(v.health());
        buf.writeFloat(v.blood());
        buf.writeFloat(v.bleeding());
        buf.writeFloat(v.dose());
        floats(buf, v.totals());
        floats(buf, v.brute());
        floats(buf, v.burn());
        floats(buf, v.organs());
        buf.writeCollection(v.wounds(), (b, w) -> {
            b.writeUtf(w.part());
            b.writeUtf(w.type());
            b.writeVarInt(w.level());
        });
    }

    private static BodyVitalsPayload read(FriendlyByteBuf buf) {
        return new BodyVitalsPayload(new BodyVitals(buf.readUUID(), buf.readUtf(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), floats(buf), floats(buf), floats(buf), floats(buf), buf.readList(b -> new BodyVitals.Wound(b.readUtf(), b.readUtf(), b.readVarInt()))));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BodyVitalsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().bodyVitals(payload.vitals));
    }
}
