package dev.mirny.zarya.access;

import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;

public class AttachmentSlotContainer implements Container {
    private final Player player;
    private final Supplier<AttachmentType<ItemStack>> type;

    public AttachmentSlotContainer(Player player, Supplier<AttachmentType<ItemStack>> type) {
        this.player = player;
        this.type = type;
    }

    private ItemStack stack() {
        return player.getData(type.get());
    }

    private void put(ItemStack stack) {
        player.setData(type.get(), stack);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return stack().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return stack();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = stack();
        if (stack.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = stack.split(amount);
        put(stack.isEmpty() ? ItemStack.EMPTY : stack);
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = stack();
        put(ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        put(stack);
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
        put(ItemStack.EMPTY);
    }
}
