package dev.mirny.zarya.block;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TartarusSealBE extends BlockEntity {
    public static final int OPEN_TICKS = 481;
    public static final float SOUND_VOLUME = 6.0F;
    private static final long LONG_AGO = -1_000_000_000L;

    private boolean open;
    private long changedAt = LONG_AGO;
    private boolean settled;
    private boolean filled;
    private boolean controllerPowered;
    private final java.util.Set<Long> poweredParts = new java.util.HashSet<>();

    public TartarusSealBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.TARTARUS_SEAL_BE.get(), pos, state);
    }

    public double position(long now) {
        long elapsed = now - changedAt;
        if (elapsed >= OPEN_TICKS) return open ? 1.0 : 0.0;
        double progress = Math.max(0, elapsed) / (double) OPEN_TICKS;
        return open ? progress : 1.0 - progress;
    }

    public boolean isMoving(long now) {
        return now - changedAt < OPEN_TICKS;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) SealLinks.sealLoaded(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) SealLinks.sealRemoved(level, worldPosition);
    }

    public boolean isOpen() {
        return open;
    }

    public long changedAt() {
        return changedAt;
    }

    public void setOpen(Level level, boolean want) {
        if (open == want) return;
        open = want;
        changedAt = level.getGameTime();
        settled = false;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        level.playSound(null, worldPosition.above(TartarusSealGeometry.HEIGHT / 2), ModSounds.TARTARUS_SEAL_MOVE.get(),
                SoundSource.BLOCKS, SOUND_VOLUME, 1.0F);
    }

    public void controllerInput(Level level, boolean on) {
        controllerPowered = on;
        refresh(level);
    }

    public void partInput(Level level, long part, boolean on) {
        if (on ? poweredParts.add(part) : poweredParts.remove(part)) refresh(level);
    }

    private void refresh(Level level) {
        setChanged();
        setOpen(level, controllerPowered || !poweredParts.isEmpty());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TartarusSealBE be) {
        if (!be.filled) {
            TartarusSealBlock.fill(level, pos, state.getValue(TartarusSealBlock.FACING));
            be.filled = true;
        }
        long now = level.getGameTime();
        boolean moving = be.isMoving(now);
        long elapsed = now - be.changedAt;
        if (!moving && be.settled) return;
        double progress = moving ? Math.max(0, elapsed) / (double) OPEN_TICKS : 1.0;
        if (moving && (elapsed & 1L) != 0) return;
        be.sync(level, pos, state.getValue(TartarusSealBlock.FACING), be.open ? progress : 1.0 - progress);
        be.settled = !moving;
    }

    private void sync(Level level, BlockPos pos, Direction facing, double position) {
        for (TartarusSealGeometry.Cell cell : TartarusSealGeometry.plugs()) {
            BlockPos target = TartarusSealBlock.cellPos(pos, facing, cell.z(), cell.y());
            BlockState current = level.getBlockState(target);
            boolean solid = current.getBlock() instanceof TartarusSealPartBlock;
            boolean covered = TartarusSealGeometry.covered(cell, position);
            if (covered && !solid && current.canBeReplaced()) {
                level.setBlock(target, TartarusSealBlock.partState(facing, cell.z(), cell.y()), Block.UPDATE_CLIENTS);
            } else if (!covered && solid) {
                level.setBlock(target, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("open", open);
        tag.putLong("changedAt", changedAt);
        tag.putBoolean("controllerPowered", controllerPowered);
        tag.putLongArray("poweredParts", poweredParts.stream().mapToLong(Long::longValue).toArray());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        open = tag.getBoolean("open");
        changedAt = tag.contains("changedAt") ? tag.getLong("changedAt") : LONG_AGO;
        controllerPowered = tag.getBoolean("controllerPowered");
        poweredParts.clear();
        for (long part : tag.getLongArray("poweredParts")) poweredParts.add(part);
        settled = false;
        filled = false;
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
