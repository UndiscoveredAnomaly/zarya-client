package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class TrayMenu extends ChestMenu {
    public static final int ROWS = 3;
    public static final int SIZE = ROWS * 9;

    public TrayMenu(int id, Inventory inventory, Container tray) {
        super(ZaryaMod.TRAY_MENU.get(), id, inventory, tray, ROWS);
        for (int i = 0; i < SIZE; i++) {
            Slot old = slots.get(i);
            Slot out = new Slot(tray, old.getContainerSlot(), old.x, old.y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            };
            out.index = i;
            slots.set(i, out);
        }
    }

    public static TrayMenu shown(int id, Inventory inventory) {
        return new TrayMenu(id, inventory, new SimpleContainer(SIZE));
    }

    public record Part(Container whole, int from) implements Container {
        @Override
        public int getContainerSize() {
            return SIZE;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < SIZE; i++) if (!getItem(i).isEmpty()) return false;
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return whole.getItem(from + slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return whole.removeItem(from + slot, amount);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return whole.removeItemNoUpdate(from + slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            whole.setItem(from + slot, stack);
        }

        @Override
        public void setChanged() {
            whole.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return whole.stillValid(player);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < SIZE; i++) setItem(i, ItemStack.EMPTY);
        }
    }
}
