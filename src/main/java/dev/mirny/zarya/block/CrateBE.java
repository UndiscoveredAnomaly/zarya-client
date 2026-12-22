package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.CrateLabel;
import dev.mirny.zarya.common.CrateStamp;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CrateBE extends BlockEntity implements ShiftStamped {
    public static final int SLOTS = 9;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    public float anim;
    public double animTime = -1;
    private int shift = UNSTAMPED;
    private CrateLabel label = CrateLabel.BLANK;
    private CrateStamp stamp = CrateStamp.NONE;

    public CrateBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CRATE_BE.get(), pos, state);
    }

    public NonNullList<ItemStack> items() {
        return items;
    }

    @Override
    public int shiftStamp() {
        return shift;
    }

    @Override
    public void setShiftStamp(int value) {
        shift = value;
        setChanged();
    }

    @Override
    public boolean expire() {
        if (level == null) return false;
        level.removeBlock(worldPosition, false);
        return true;
    }

    private static CompoundTag saveLabel(CrateLabel label) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("shift", label.shift());
        tag.putInt("order", label.order());
        tag.putString("contents", label.contents());
        tag.putInt("fault", label.fault());
        return tag;
    }

    private static CrateLabel loadLabel(CompoundTag tag) {
        return new CrateLabel(tag.getInt("shift"), tag.getInt("order"), tag.getString("contents"), tag.getInt("fault"));
    }

    public CrateLabel label() {
        return label;
    }

    public CrateStamp stamp() {
        return stamp;
    }

    public void setLabel(CrateLabel value) {
        label = value;
        changed();
    }

    public void setStamp(CrateStamp value) {
        stamp = value;
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("label", saveLabel(label));
        tag.putInt("stamp", stamp.ordinal());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrateBE be) {
        if (level.getGameTime() % 40 == (pos.asLong() & 7) * 5) ServerLogic.get().crateTick(level, pos, state, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("shift", shift);
        tag.put("label", saveLabel(label));
        tag.putInt("stamp", stamp.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        for (int i = 0; i < SLOTS; i++) items.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        shift = tag.contains("shift") ? tag.getInt("shift") : UNSTAMPED;
        label = tag.contains("label") ? loadLabel(tag.getCompound("label")) : CrateLabel.BLANK;
        stamp = CrateStamp.byOrdinal(tag.getInt("stamp"));
    }
}
