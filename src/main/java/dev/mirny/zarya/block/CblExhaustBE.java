package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CblExhaustBE extends BlockEntity {
    public boolean venting;
    public boolean purging;

    public CblExhaustBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CBL_EXHAUST_BE.get(), pos, state);
    }

    public int cbl() {
        return ((CblExhaustBlock) getBlockState().getBlock()).cbl();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CblExhaustBE be) {
        ServerLogic.get().cblExhaustTick(level, pos, state, be);
    }

    public void show(boolean venting, boolean purging) {
        if (this.venting == venting && this.purging == purging) return;
        this.venting = venting;
        this.purging = purging;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("venting", venting);
        tag.putBoolean("purging", purging);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        venting = tag.getBoolean("venting");
        purging = tag.getBoolean("purging");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
