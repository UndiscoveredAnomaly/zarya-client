package dev.mirny.zarya.access;

import dev.mirny.zarya.block.KeycardReaderBE;
import dev.mirny.zarya.block.KeycardReaderBlock;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ReaderConfigData(BlockPos pos, Set<AccessFlag> required, boolean requireAll, boolean remote, boolean toggle,
                               BlockPos target, int pulseSeconds, Department department, boolean locker, boolean sync) {
    public static final int MIN_PULSE = 1;
    public static final int MAX_PULSE = 60;

    public static final StreamCodec<FriendlyByteBuf, ReaderConfigData> CODEC = StreamCodec.of(
            (buf, d) -> {
                buf.writeBlockPos(d.pos);
                buf.writeVarInt(d.required.size());
                for (AccessFlag flag : d.required) buf.writeEnum(flag);
                buf.writeBoolean(d.requireAll);
                buf.writeBoolean(d.remote);
                buf.writeBoolean(d.toggle);
                buf.writeBoolean(d.target != null);
                if (d.target != null) buf.writeBlockPos(d.target);
                buf.writeVarInt(d.pulseSeconds);
                buf.writeEnum(d.department);
                buf.writeBoolean(d.locker);
                buf.writeBoolean(d.sync);
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                int count = buf.readVarInt();
                Set<AccessFlag> flags = EnumSet.noneOf(AccessFlag.class);
                for (int i = 0; i < Math.min(count, AccessFlag.values().length); i++) flags.add(buf.readEnum(AccessFlag.class));
                boolean requireAll = buf.readBoolean();
                boolean remote = buf.readBoolean();
                boolean toggle = buf.readBoolean();
                BlockPos target = buf.readBoolean() ? buf.readBlockPos() : null;
                int pulse = buf.readVarInt();
                Department department = buf.readEnum(Department.class);
                boolean locker = buf.readBoolean();
                boolean sync = buf.readBoolean();
                return new ReaderConfigData(pos, flags, requireAll, remote, toggle, target, pulse, department, locker, sync);
            });

    public ReaderConfigData {
        required = required.isEmpty() ? EnumSet.noneOf(AccessFlag.class) : EnumSet.copyOf(required);
    }

    public static ReaderConfigData of(KeycardReaderBE be) {
        return new ReaderConfigData(be.getBlockPos(), be.required, be.requireAll, be.remote, be.toggle, be.target,
                be.pulseTicks / 20, be.getBlockState().getValue(KeycardReaderBlock.DEPARTMENT), false, false);
    }

    public static ReaderConfigData of(dev.mirny.zarya.block.LockerBE be) {
        return new ReaderConfigData(be.getBlockPos(), be.required, be.requireAll, false, false, null, ReaderConfigData.MIN_PULSE,
                Department.NONE, true, false);
    }
}
