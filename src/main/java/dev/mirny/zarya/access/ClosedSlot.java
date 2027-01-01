package dev.mirny.zarya.access;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ClosedSlot extends Slot {
    private static final int AWAY = -10000;

    public ClosedSlot(Slot closed) {
        super(closed.container, closed.getContainerSlot(), AWAY, AWAY);
        index = closed.index;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }
}
