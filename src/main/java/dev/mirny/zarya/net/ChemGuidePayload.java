package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ChemGuide;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChemGuidePayload(ChemGuide guide) implements CustomPacketPayload {
    public static final Type<ChemGuidePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chem_guide"));

    public static final StreamCodec<FriendlyByteBuf, ChemGuidePayload> CODEC =
            StreamCodec.of((buf, p) -> p.guide.write(buf), buf -> new ChemGuidePayload(ChemGuide.read(buf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChemGuidePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().chemGuide(payload.guide));
    }
}
