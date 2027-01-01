package dev.mirny.zarya.item;

import net.minecraft.world.item.ItemStack;

public interface Pouch {
    int rows();

    int perSlot();

    boolean accepts(ItemStack stack);
}
