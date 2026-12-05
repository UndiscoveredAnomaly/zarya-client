package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MiniMonitorBE extends BlockEntity {
    public MiniMonitorBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.MINI_MONITOR_BE.get(), pos, state);
    }

    public MiniMonitorVariant variant() {
        return ((MiniMonitorBlock) getBlockState().getBlock()).variant();
    }
}
