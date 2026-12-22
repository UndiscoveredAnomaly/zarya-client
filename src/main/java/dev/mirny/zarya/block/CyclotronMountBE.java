package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CyclotronMountBE extends BlockEntity {
    public long pullStart = -1;
    public UUID puller;
    public float progress = -1;
    public float fold = -1;
    public double animTime = -1;
    public int shownCell = -2;
    public double slideStart = -1000;

    public CyclotronMountBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CYCLOTRON_MOUNT_BE.get(), pos, state);
    }

    public boolean pulling(long now) {
        return MountMotion.pulling(pullStart, now);
    }

    public void startPull(long now, UUID who) {
        pullStart = now;
        puller = who;
    }

    public void endPull() {
        pullStart = -1;
        puller = null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        pullStart = tag.contains("pull") ? tag.getLong("pull") : -1;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("pull", pullStart);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
