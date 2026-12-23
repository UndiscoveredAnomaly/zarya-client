package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.NukeView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record NukePayload(NukeView view) implements CustomPacketPayload {
    public static final Type<NukePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "nuke"));

    public static final StreamCodec<FriendlyByteBuf, NukePayload> CODEC = StreamCodec.of(NukePayload::write, NukePayload::read);

    private static void write(FriendlyByteBuf buf, NukePayload p) {
        NukeView v = p.view;
        buf.writeVarInt(v.screen());
        buf.writeVarInt(v.digits());
        buf.writeDouble(v.left());
        buf.writeDouble(v.armedFor());
        buf.writeDouble(v.boot());
        buf.writeBoolean(v.diskIn());
        buf.writeBoolean(v.codeOk());
        buf.writeBoolean(v.armed());
        buf.writeBoolean(v.coverOff());
        buf.writeBoolean(v.blast());
        buf.writeLong(v.flips());
        buf.writeInt(v.pressed());
        buf.writeInt(v.presses());
    }

    private static NukePayload read(FriendlyByteBuf buf) {
        return new NukePayload(new NukeView(buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readLong(), buf.readInt(), buf.readInt()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(NukePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().nuke(payload.view));
    }
}
