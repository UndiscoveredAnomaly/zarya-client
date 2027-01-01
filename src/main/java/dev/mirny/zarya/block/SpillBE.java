package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SpillBE extends BlockEntity implements ShiftStamped {
    private static final int CHECK = 20;
    private int shiftStamp;

    public SpillBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.SPILL_BE.get(), pos, state);
    }

    static void tick(Level level, BlockPos pos, BlockState state, SpillBE be) {
        if (level.getGameTime() % CHECK == 0) ServerLogic.get().shiftRefresh(level, be);
    }

    @Override
    public int shiftStamp() {
        return shiftStamp;
    }

    @Override
    public void setShiftStamp(int shift) {
        shiftStamp = shift;
        setChanged();
    }

    @Override
    public boolean expire() {
        if (level != null) level.removeBlock(worldPosition, false);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(KEY, shiftStamp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        shiftStamp = tag.getInt(KEY);
    }
}
