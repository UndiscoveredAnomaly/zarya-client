package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class StatusScreenBE extends BlockEntity {
    public StatusScreenBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.STATUS_BE.get(), pos, state);
    }
}
