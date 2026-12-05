package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CoreBE extends BlockEntity {
    public CoreBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.REACTOR_CORE_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoreBE be) {
        ServerLogic.get().coreTick(level, pos);
    }
}
