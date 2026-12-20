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

public class QpuMountBE extends BlockEntity {
    public static final long SETTLED = -1_000_000L;

    private final QpuSwap swap = new QpuSwap();
    private long moveStart = SETTLED;
    private int seenShift;

    public QpuMountBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.QPU_MOUNT_BE.get(), pos, blockState);
    }

    public QpuSwap swap() {
        return swap;
    }

    public int seenShift() {
        return seenShift;
    }

    public void seenShift(int value) {
        seenShift = value;
    }

    public long moveStart() {
        return moveStart;
    }

    public static boolean out(QpuSwap.Phase phase) {
        return phase == QpuSwap.Phase.OUT || phase == QpuSwap.Phase.EMPTY || phase == QpuSwap.Phase.GREEN;
    }

    public void changed(boolean moved) {
        if (moved && level != null) moveStart = level.getGameTime();
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, QpuMountBE be) {
        if (level.getGameTime() % 40 == 0) QpuFaceplateBlock.ensure(level, pos, state.getValue(QpuMountBlock.FACING));
        ServerLogic.get().qpuTick(level, pos, state, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("phase", swap.phase().ordinal());
        tag.putLongArray("lit", swap.litBits());
        tag.putLong("moveStart", moveStart);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        swap.restore(tag.getInt("phase"), tag.getLongArray("lit"));
        moveStart = tag.contains("moveStart") ? tag.getLong("moveStart") : SETTLED;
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
