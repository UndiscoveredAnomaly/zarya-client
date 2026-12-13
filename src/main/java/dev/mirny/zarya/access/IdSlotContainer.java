package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class IdSlotContainer implements Container {
    private final Player player;

    public IdSlotContainer(Player player) {
        this.player = player;
    }

    public static ItemStack card(Player player) {
        return player.getData(ZaryaMod.ID_SLOT.get());
    }

    public static void setCard(Player player, ItemStack stack) {
        player.setData(ZaryaMod.ID_SLOT.get(), stack);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return card(player).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return card(player);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = card(player);
        if (stack.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = stack.split(amount);
        setCard(player, stack.isEmpty() ? ItemStack.EMPTY : stack);
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = card(player);
        setCard(player, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        setCard(player, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        setCard(player, ItemStack.EMPTY);
    }
}
