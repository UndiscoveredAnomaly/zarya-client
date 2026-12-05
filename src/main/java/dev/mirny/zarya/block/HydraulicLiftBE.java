package dev.mirny.zarya.block;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HydraulicLiftBE extends BlockEntity {
    public static final float LIFT_VOLUME = 0.8F;

    private boolean played = false;

    public HydraulicLiftBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.HYDRAULIC_LIFT_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HydraulicLiftBE be) {
        if (level.getServer() == null) return;
        boolean on = level.hasNeighborSignal(pos);
        if (on != state.getValue(HydraulicLiftBlock.POWERED)) {
            level.setBlock(pos, state.setValue(HydraulicLiftBlock.POWERED, on), Block.UPDATE_ALL);
        }
        if (on && !be.played) {
            level.playSound(null, pos, ModSounds.HYDRAULIC_LIFT.get(), SoundSource.BLOCKS, LIFT_VOLUME, 1.0F);
            be.played = true;
        }
        if (!on) be.played = false;
    }
}
