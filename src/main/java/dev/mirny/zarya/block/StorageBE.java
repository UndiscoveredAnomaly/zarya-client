package dev.mirny.zarya.block;

import dev.mirny.zarya.common.ShiftStamped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class StorageBE extends MachineBE implements MenuProvider, ShiftStamped {
    private static final double REACH = 8;

    private final SimpleContainer items;
    private NonNullList<ItemStack> stock;
    private int stockShift = UNSTAMPED;
    private CompoundTag memory = new CompoundTag();

    public StorageBE(BlockPos pos, BlockState state) {
        super(pos, state);
        items = new SimpleContainer(kind().slots()) {
            @Override
            public boolean stillValid(Player player) {
                return !isRemoved() && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= REACH * REACH;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                StorageBE.this.setChanged();
            }
        };
    }

    public CompoundTag memory() {
        return memory;
    }

    public SimpleContainer items() {
        return items;
    }

    public boolean viewed() {
        if (level == null) return false;
        for (Player player : level.players()) if (player.containerMenu instanceof ChestMenu menu && menu.getContainer() == items) return true;
        return false;
    }

    public void doorSound(boolean open) {
        if (level != null) level.playSound(null, worldPosition, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.4F, 1.2F);
    }

    @Override
    public int shiftStamp() {
        return stockShift;
    }

    @Override
    public void setShiftStamp(int shift) {
        stockShift = shift;
        setChanged();
    }

    @Override
    public boolean expire() {
        if (level == null || viewed()) return false;
        if (stock == null) return true;
        for (int i = 0; i < items.getContainerSize(); i++) items.setItem(i, stock.get(i).copy());
        return true;
    }

    public void sync(int shift) {
        stock = NonNullList.withSize(items.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < stock.size(); i++) stock.set(i, items.getItem(i).copy());
        stockShift = shift;
        setChanged();
    }

    public int stockedStacks() {
        int count = 0;
        for (ItemStack stack : items.getItems()) if (!stack.isEmpty()) count++;
        return count;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        int rows = items.getContainerSize() / 9;
        return new ChestMenu(rows == 1 ? MenuType.GENERIC_9x1 : rows == 2 ? MenuType.GENERIC_9x2 : MenuType.GENERIC_9x3, id, inventory, items, rows);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("storage", ContainerHelper.saveAllItems(new CompoundTag(), items.getItems(), registries));
        tag.putInt("stock_shift", stockShift);
        tag.put("memory", memory);
        if (stock != null) tag.put("stock", ContainerHelper.saveAllItems(new CompoundTag(), stock, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (!tag.contains("storage")) return;
        items.getItems().clear();
        ContainerHelper.loadAllItems(tag.getCompound("storage"), items.getItems(), registries);
        stockShift = tag.contains("stock_shift") ? tag.getInt("stock_shift") : UNSTAMPED;
        memory = tag.getCompound("memory").copy();
        stock = null;
        if (tag.contains("stock")) {
            stock = NonNullList.withSize(items.getContainerSize(), ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound("stock"), stock, registries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.remove("storage");
        tag.remove("stock");
        tag.remove("memory");
        return tag;
    }
}
