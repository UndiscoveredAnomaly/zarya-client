package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HologramBE extends BlockEntity {
    private long[] spots = {};
    private HologramLook trainLook = HologramLook.OFF;

    public HologramBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.HOLOGRAM_BE.get(), pos, state);
    }

    public long[] spots() {
        return spots.clone();
    }

    public void setSpots(long[] value) {
        spots = value.clone();
        setChanged();
    }

    public HologramLook trainLook() {
        return trainLook;
    }

    public void setTrainLook(HologramLook look) {
        trainLook = look;
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && spots.length > 0) ServerLogic.get().crossingLoaded(level, worldPosition, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (spots.length == 0) return;
        long[] relative = new long[spots.length];
        for (int i = 0; i < spots.length; i++) relative[i] = BlockPos.of(spots[i]).subtract(worldPosition).asLong();
        tag.putLongArray("spots", relative);
        tag.putInt("train_look", trainLook.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        long[] relative = tag.getLongArray("spots");
        spots = new long[relative.length];
        for (int i = 0; i < relative.length; i++) spots[i] = BlockPos.of(relative[i]).offset(worldPosition).asLong();
        trainLook = HologramLook.ofLevel(tag.getInt("train_look"));
    }
}
