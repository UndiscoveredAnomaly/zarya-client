package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MonitorBE extends BlockEntity {
    public MonitorBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.MONITOR_BE.get(), pos, state);
    }

    public MonitorKind kind() {
        return ((MonitorBlock) getBlockState().getBlock()).kind();
    }
}
