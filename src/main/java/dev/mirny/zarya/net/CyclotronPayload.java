package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.CyclotronView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CyclotronPayload(CyclotronView view) implements CustomPacketPayload {
    public static final Type<CyclotronPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "cyclotron"));

    public static final StreamCodec<FriendlyByteBuf, CyclotronPayload> CODEC = StreamCodec.of(CyclotronPayload::write, CyclotronPayload::read);

    private static void write(FriendlyByteBuf buf, CyclotronPayload p) {
        CyclotronView v = p.view;
        buf.writeVarInt(v.state());
        buf.writeVarInt(v.grade());
        buf.writeVarInt(v.beam());
        buf.writeVarInt(v.coolant());
        buf.writeVarInt(v.phase());
        buf.writeVarInt(v.phases());
        buf.writeDouble(v.phaseLeft());
        buf.writeDouble(v.temp());
        buf.writeDouble(v.low());
        buf.writeDouble(v.high());
        buf.writeDouble(v.stray());
        buf.writeDouble(v.requiredMw());
        buf.writeDouble(v.outputMw());
        buf.writeDouble(v.lockout());
        buf.writeUtf(v.recipe());
        buf.writeUtf(v.phaseName());
        buf.writeUtf(v.failure());
        buf.writeVarInt(v.cells());
        buf.writeVarInt(v.mounts());
        buf.writeDouble(v.warn());
        buf.writeDouble(v.fault());
        buf.writeVarInt(v.damaged());
        buf.writeBoolean(v.acked());
        buf.writeBoolean(v.mix());
    }

    private static CyclotronPayload read(FriendlyByteBuf buf) {
        return new CyclotronPayload(new CyclotronView(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readUtf(), buf.readUtf(), buf.readUtf(),
                buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CyclotronPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().cyclotron(payload.view));
    }
}
