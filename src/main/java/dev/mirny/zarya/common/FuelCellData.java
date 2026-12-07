package dev.mirny.zarya.common;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class FuelCellData {
    public static final String TAG = "zarya_cell_fuel";
    public static final double FULL = 100.0;

    private FuelCellData() {
    }

    public static double fuel(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom != null && custom.contains(TAG)) return clamp(custom.copyTag().getDouble(TAG));
        return stack.is(ZaryaMod.SPENT_FUEL_CELL.get()) ? 0 : FULL;
    }

    public static void setFuel(ItemStack stack, double fuel) {
        if (stack.isEmpty()) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putDouble(TAG, clamp(fuel)));
    }

    public static boolean spent(ItemStack stack) {
        return fuel(stack) <= 0.0001;
    }

    public static double clamp(double fuel) {
        return Math.max(0, Math.min(FULL, fuel));
    }
}
