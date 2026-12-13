package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SealOutputBE extends BlockEntity {
    public SealOutputBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.SEAL_OUTPUT_BE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) SealLinks.outputLoaded(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) SealLinks.outputRemoved(level, worldPosition);
    }
}
