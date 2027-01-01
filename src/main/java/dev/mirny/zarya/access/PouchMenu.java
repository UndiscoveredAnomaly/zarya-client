package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.Pouch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class PouchMenu extends ChestMenu {
    private static final int COLUMNS = 9;

    private final Inventory inventory;
    private final int held;
    private final ItemStack stack;

    private PouchMenu(int id, Inventory inventory, int held, ItemStack stack, Pouch pouch, SimpleContainer items) {
        super(ZaryaMod.POUCH_MENU.get(), id, inventory, items, pouch.rows());
        this.inventory = inventory;
        this.held = held;
        this.stack = stack;
        for (int i = 0; i < slots.size(); i++) {
            Slot old = slots.get(i);
            if (old.container == items) replace(i, new Inside(old, pouch));
            else if (old.getContainerSlot() == held) replace(i, new Locked(old));
        }
    }

    public static PouchMenu open(int id, Inventory inventory, int held) {
        ItemStack stack = inventory.getItem(held);
        Pouch pouch = (Pouch) stack.getItem();
        SimpleContainer items = new SimpleContainer(pouch.rows() * COLUMNS);
        fill(items, stack, pouch);
        items.addListener(changed -> stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items.getItems())));
        return new PouchMenu(id, inventory, held, stack, pouch, items);
    }

    public static void write(RegistryFriendlyByteBuf buf, Inventory inventory, int held) {
        buf.writeVarInt(held);
        buf.writeVarInt(BuiltInRegistries.ITEM.getId(inventory.getItem(held).getItem()));
    }

    public static PouchMenu shown(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        int held = buf.readVarInt();
        Pouch pouch = (Pouch) BuiltInRegistries.ITEM.byId(buf.readVarInt());
        return new PouchMenu(id, inventory, held, ItemStack.EMPTY, pouch, new SimpleContainer(pouch.rows() * COLUMNS));
    }

    private static void fill(SimpleContainer items, ItemStack stack, Pouch pouch) {
        ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        contents.copyInto(items.getItems());
        for (int i = 0; i < items.getContainerSize(); i++) {
            ItemStack in = items.getItem(i);
            for (int free = 0; free < items.getContainerSize() && in.getCount() > pouch.perSlot(); free++) {
                if (items.getItem(free).isEmpty()) items.getItems().set(free, in.split(pouch.perSlot()));
            }
        }
    }

    private void replace(int index, Slot slot) {
        slot.index = index;
        slots.set(index, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return stack.isEmpty() || inventory.getItem(held) == stack;
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (type == ClickType.SWAP && button == held) return;
        super.clicked(slot, button, type, player);
    }

    private static final class Inside extends Slot {
        private final Pouch pouch;

        Inside(Slot at, Pouch pouch) {
            super(at.container, at.getContainerSlot(), at.x, at.y);
            this.pouch = pouch;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return pouch.accepts(stack);
        }

        @Override
        public int getMaxStackSize() {
            return Math.min(container.getMaxStackSize(), pouch.perSlot());
        }
    }

    private static final class Locked extends Slot {
        Locked(Slot at) {
            super(at.container, at.getContainerSlot(), at.x, at.y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
