package dev.mirny.zarya.access;

import dev.mirny.zarya.item.HeadsetItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class HeadsetSlot extends Slot {
    public static final int X = 77;
    public static final int Y = 26;
    public static final int CREATIVE_X = 127;
    public static final int CREATIVE_Y = 38;

    public HeadsetSlot(Player player) {
        super(new HeadsetSlotContainer(player), 0, X, Y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.getItem() instanceof HeadsetItem;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
