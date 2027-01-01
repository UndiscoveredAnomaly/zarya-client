package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ChemScreen;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChemLabelOpenPayload(BlockPos pos, String field, String text) implements CustomPacketPayload {
    private static final int FIELD_LIMIT = 8;
    public static final Type<ChemLabelOpenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chem_label_open"));
    public static final StreamCodec<FriendlyByteBuf, ChemLabelOpenPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBlockPos(p.pos);
        buf.writeUtf(p.field, FIELD_LIMIT);
        buf.writeUtf(p.text, ChemScreen.NAME_LIMIT);
    }, buf -> new ChemLabelOpenPayload(buf.readBlockPos(), buf.readUtf(FIELD_LIMIT), buf.readUtf(ChemScreen.NAME_LIMIT)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChemLabelOpenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().chemLabel(payload.pos, payload.field, payload.text));
    }
}
