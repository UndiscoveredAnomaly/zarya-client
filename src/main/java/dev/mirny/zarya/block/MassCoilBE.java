package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MassCoilBE extends BlockEntity {
    public MassCoilBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.MASS_COIL_BE.get(), pos, state);
    }
}
