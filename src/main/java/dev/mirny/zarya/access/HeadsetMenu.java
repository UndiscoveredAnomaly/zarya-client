package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.chat.RadioAccess;
import dev.mirny.zarya.item.HeadsetItem;
import dev.mirny.zarya.item.RadioKeyItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class HeadsetMenu extends AbstractContainerMenu {
    public static final int KEY_X = 62;
    public static final int KEY_Y = 20;
    public static final int WIDTH = 176;
    public static final int HEIGHT = 132;

    private final Inventory inventory;
    private final int headsetSlot;
    private final SimpleContainer keys = new SimpleContainer(RadioAccess.KEY_SLOTS);
    private boolean loading;

    public HeadsetMenu(int id, Inventory inventory, int headsetSlot) {
        super(ZaryaMod.HEADSET_MENU.get(), id);
        this.inventory = inventory;
        this.headsetSlot = headsetSlot;
        loading = true;
        List<ItemStack> held = HeadsetItem.keyStacks(headset());
        for (int i = 0; i < held.size() && i < RadioAccess.KEY_SLOTS; i++) keys.setItem(i, held.get(i).copy());
        loading = false;
        keys.addListener(c -> save());
        for (int i = 0; i < RadioAccess.KEY_SLOTS; i++) addSlot(new KeySlot(keys, i, KEY_X + i * 18, KEY_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new LockedSlot(inventory, col + row * 9 + 9, 8 + col * 18, 49 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new LockedSlot(inventory, col, 8 + col * 18, 107));
    }

    private ItemStack headset() {
        return inventory.getItem(headsetSlot);
    }

    private void save() {
        if (loading) return;
        ItemStack headset = headset();
        if (!(headset.getItem() instanceof HeadsetItem)) return;
        List<ItemStack> held = new ArrayList<>();
        for (int i = 0; i < keys.getContainerSize(); i++) if (!keys.getItem(i).isEmpty()) held.add(keys.getItem(i).copy());
        headset.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(held));
    }

    @Override
    public boolean stillValid(Player player) {
        return headset().getItem() instanceof HeadsetItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int inventoryEnd = slots.size();
        if (index < RadioAccess.KEY_SLOTS) {
            if (!moveItemStackTo(stack, RadioAccess.KEY_SLOTS, inventoryEnd, true)) return ItemStack.EMPTY;
        } else if (!(stack.getItem() instanceof RadioKeyItem) || !moveItemStackTo(stack, 0, RadioAccess.KEY_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    private static final class KeySlot extends Slot {
        KeySlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof RadioKeyItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    private final class LockedSlot extends Slot {
        LockedSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return getContainerSlot() != headsetSlot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() != headsetSlot;
        }
    }
}
