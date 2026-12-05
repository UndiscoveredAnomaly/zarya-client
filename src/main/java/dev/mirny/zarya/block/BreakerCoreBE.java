package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BreakerCoreBE extends BlockEntity {
    public BreakerCoreBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.BREAKER_CORE_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BreakerCoreBE be) {
        ServerLogic.get().breakerCoreTick(level, pos, state);
    }
}
