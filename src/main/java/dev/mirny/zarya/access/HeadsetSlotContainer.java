package dev.mirny.zarya.access;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HeadsetSlotContainer extends AttachmentSlotContainer {
    public HeadsetSlotContainer(Player player) {
        super(player, ZaryaMod.HEADSET_SLOT);
    }

    public static ItemStack headset(Player player) {
        return player.getData(ZaryaMod.HEADSET_SLOT.get());
    }

    public static void setHeadset(Player player, ItemStack stack) {
        player.setData(ZaryaMod.HEADSET_SLOT.get(), stack);
    }
}
