package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CoolantReservoirBE extends BlockEntity {
    public CoolantReservoirBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.COOLANT_RESERVOIR_BE.get(), pos, state);
    }
}
