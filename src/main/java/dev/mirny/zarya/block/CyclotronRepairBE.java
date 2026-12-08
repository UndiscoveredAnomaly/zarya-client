package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CyclotronRepairBE extends BlockEntity {
    public boolean damaged;
    public Object serverState;

    public CyclotronRepairBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CYCLOTRON_REPAIR_BE.get(), pos, state);
    }

    public CyclotronRepairBlock block() {
        return (CyclotronRepairBlock) getBlockState().getBlock();
    }

    public void press(ServerPlayer player) {
        ServerLogic.get().cyclotronRepairPress(this, player);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CyclotronRepairBE be) {
        ServerLogic.get().cyclotronRepairTick(level, pos, state, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("damaged", damaged);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        damaged = tag.getBoolean("damaged");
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
