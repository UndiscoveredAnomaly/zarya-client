package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.WeaponBeaconChoice;
import dev.mirny.zarya.item.WeaponBeaconItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class WeaponBeaconMenu extends AbstractContainerMenu {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 96;

    private final Inventory inventory;
    private final int beaconSlot;

    public WeaponBeaconMenu(int id, Inventory inventory, int beaconSlot) {
        super(ZaryaMod.WEAPON_BEACON_MENU.get(), id);
        this.inventory = inventory;
        this.beaconSlot = beaconSlot;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        WeaponBeaconChoice[] choices = WeaponBeaconChoice.values();
        if (button < 0 || button >= choices.length) return false;
        if (!(inventory.getItem(beaconSlot).getItem() instanceof WeaponBeaconItem)) return false;
        if (!WeaponBeaconChoice.available()) {
            player.displayClientMessage(Component.literal("The weapon pack is not loaded."), true);
            return false;
        }
        inventory.setItem(beaconSlot, ItemStack.EMPTY);
        for (ItemStack stack : choices[button].build()) player.getInventory().placeItemBackInInventory(stack);
        if (player instanceof ServerPlayer serverPlayer) serverPlayer.closeContainer();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return inventory.getItem(beaconSlot).getItem() instanceof WeaponBeaconItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
