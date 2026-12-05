package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RackBE extends BlockEntity {
    public long litTick = Long.MIN_VALUE;
    public int[] lit = new int[0];
    public int litCount;

    public RackBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.RACK_BE.get(), pos, state);
    }

    public RackKind kind() {
        return ((RackBlock) getBlockState().getBlock()).kind();
    }
}
