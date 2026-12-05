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

public class MrsaBE extends BlockEntity {
    private MrsaHatch.State hatch = MrsaHatch.State.CLOSED;

    public MrsaBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.MRSA_BE.get(), pos, blockState);
    }

    public MrsaHatch.State hatch() {
        return hatch;
    }

    public void setHatch(MrsaHatch.State state) {
        if (state == hatch) return;
        hatch = state;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MrsaBE be) {
        ServerLogic.get().mrsaTick(level, pos, state, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("hatch", hatch.name());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        try {
            hatch = MrsaHatch.State.valueOf(tag.getString("hatch"));
        } catch (IllegalArgumentException e) {
            hatch = MrsaHatch.State.CLOSED;
        }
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
