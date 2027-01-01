package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.SurgeryView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SurgeryConsoleBE extends BlockEntity {
    private SurgeryView view = SurgeryView.EMPTY;

    public SurgeryConsoleBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.SURGERY_CONSOLE_BE.get(), pos, state);
    }

    public SurgeryView view() {
        return view;
    }

    public void show(SurgeryView now) {
        if (view.equals(now) || level == null) return;
        view = now;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("view", view.save());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        view = tag.contains("view") ? SurgeryView.load(tag.getCompound("view")) : SurgeryView.EMPTY;
    }
}
