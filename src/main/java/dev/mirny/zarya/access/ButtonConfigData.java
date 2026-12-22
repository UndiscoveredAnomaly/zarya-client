package dev.mirny.zarya.access;

import dev.mirny.zarya.block.ButtonColour;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ButtonConfigData(BlockPos pos, boolean toggle, int pulseSeconds, ButtonColour colour, boolean linked,
                               boolean remote, BlockPos target) {
    public static final StreamCodec<FriendlyByteBuf, ButtonConfigData> CODEC = StreamCodec.of(
            (buf, d) -> {
                buf.writeBlockPos(d.pos);
                buf.writeBoolean(d.toggle);
                buf.writeVarInt(d.pulseSeconds);
                buf.writeEnum(d.colour);
                buf.writeBoolean(d.linked);
                buf.writeBoolean(d.remote);
                buf.writeBoolean(d.target != null);
                if (d.target != null) buf.writeBlockPos(d.target);
            },
            buf -> new ButtonConfigData(buf.readBlockPos(), buf.readBoolean(), buf.readVarInt(),
                    buf.readEnum(ButtonColour.class), buf.readBoolean(),
                    buf.readBoolean(), buf.readBoolean() ? buf.readBlockPos() : null));
}
