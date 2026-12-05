package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SwitchgearBE extends BlockEntity {
    public float leverShown = -1;
    public float needleShown1 = -72;
    public float needleShown2 = -72;
    public double lastFrame = -1;

    public SwitchgearBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.SWITCHGEAR_BE.get(), pos, state);
    }
}
