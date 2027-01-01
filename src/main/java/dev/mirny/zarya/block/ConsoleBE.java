package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.panel.DeckState;
import dev.mirny.zarya.panel.PanelDef;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ConsoleBE extends BlockEntity implements DeckState {
    public static final long PRESS_TICKS = 6;

    private final byte[] state;
    private final long[] pressed;

    public ConsoleBE(BlockPos pos, BlockState blockState) {
        super(ZaryaMod.CONSOLE_BE.get(), pos, blockState);
        int n = ((ConsoleBlock) blockState.getBlock()).def().presses();
        state = new byte[n];
        pressed = new long[n];
        Arrays.fill(pressed, Long.MIN_VALUE / 2);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && def().station() != null && level.getServer() != null) level.getServer().execute(() -> ConsoleBlock.fillUp(level, worldPosition));
        if (level != null && def() == dev.mirny.zarya.panel.PanelDefs.SEAL) SealLinks.panelLoaded(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && def() == dev.mirny.zarya.panel.PanelDefs.SEAL) SealLinks.panelRemoved(level, worldPosition);
    }

    public PanelDef def() {
        return ((ConsoleBlock) getBlockState().getBlock()).def();
    }

    @Override
    public int state(int index) {
        return state[index];
    }

    @Override
    public boolean isPressed(int index, long now) {
        return now - pressed[index] < PRESS_TICKS;
    }

    @Override
    public void press(int index, long now) {
        pressed[index] = now;
        sync();
    }

    @Override
    public void set(int index, int value) {
        state[index] = (byte) value;
        setChanged();
        sync();
    }

    @Override
    public void cycle(int index, int count) {
        set(index, (state[index] + 1) % count);
    }

    private void sync() {
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByteArray("state", state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        byte[] saved = tag.getByteArray("state");
        System.arraycopy(saved, 0, state, 0, Math.min(saved.length, state.length));
        long[] p = tag.getLongArray("pressed");
        System.arraycopy(p, 0, pressed, 0, Math.min(p.length, pressed.length));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putLongArray("pressed", pressed);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
