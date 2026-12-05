package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CblEmitterBE extends BlockEntity {
    public CblEmitterBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CBL_EMITTER_BE.get(), pos, state);
    }
}
