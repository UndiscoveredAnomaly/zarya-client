package dev.mirny.zarya.access;

import com.mojang.datafixers.util.Pair;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class IdCardSlot extends Slot {
    public static final int X = 77;
    public static final int Y = 44;
    public static final int CREATIVE_X = 127;
    public static final int CREATIVE_Y = 20;
    private static final ResourceLocation EMPTY_ICON = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "item/empty_id_slot");

    public IdCardSlot(Player player) {
        super(new IdSlotContainer(player), 0, X, Y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.getItem() instanceof IdCardItem;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ICON);
    }
}
