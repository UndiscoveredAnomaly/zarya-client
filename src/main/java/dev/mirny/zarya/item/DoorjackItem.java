package dev.mirny.zarya.item;

import dev.mirny.zarya.common.DoorjackCharges;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class DoorjackItem extends Item {
    public static final String CHARGES = "charges";
    public static final String RECHARGE = "recharge";
    public static final String SHIFT = "shift";

    public DoorjackItem(Properties properties) {
        super(properties);
    }

    public static int charges(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(CHARGES) ? tag.getInt(CHARGES) : DoorjackCharges.MAX;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) ServerLogic.get().doorjackTick(level, stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return charges(stack) < DoorjackCharges.MAX;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13F * charges(stack) / DoorjackCharges.MAX);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(charges(stack) / (float) DoorjackCharges.MAX / 3F, 1F, 1F);
    }

    public static long[] recharge(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLongArray(RECHARGE);
    }
}
