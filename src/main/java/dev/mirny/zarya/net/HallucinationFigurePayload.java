package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HallucinationFigurePayload(double x, double y, double z, float height) implements CustomPacketPayload {
    public static final Type<HallucinationFigurePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "hallucination_figure"));

    public static final StreamCodec<FriendlyByteBuf, HallucinationFigurePayload> CODEC = StreamCodec.of(HallucinationFigurePayload::write, HallucinationFigurePayload::read);

    private static void write(FriendlyByteBuf buf, HallucinationFigurePayload p) {
        buf.writeDouble(p.x);
        buf.writeDouble(p.y);
        buf.writeDouble(p.z);
        buf.writeFloat(p.height);
    }

    private static HallucinationFigurePayload read(FriendlyByteBuf buf) {
        return new HallucinationFigurePayload(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HallucinationFigurePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().hallucinationFigure(payload));
    }
}
