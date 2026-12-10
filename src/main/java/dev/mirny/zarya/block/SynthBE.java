package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SynthBE extends BlockEntity {
    public SynthBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.SYNTH_BE.get(), pos, state);
    }

    public int quarter() {
        return SynthBlock.quarter(getBlockState());
    }
}
