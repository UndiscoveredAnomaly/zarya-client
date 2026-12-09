package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CyclotronExhaustBE extends BlockEntity {
    public CyclotronExhaustBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CYCLOTRON_EXHAUST_BE.get(), pos, state);
    }
}
