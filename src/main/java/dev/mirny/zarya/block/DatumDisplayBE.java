package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DatumDisplayBE extends BlockEntity {
    public DatumDisplayBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.DATUM_DISPLAY_BE.get(), pos, state);
    }

    public DatumDisplayVariant variant() {
        return ((DatumDisplayBlock) getBlockState().getBlock()).variant();
    }
}
