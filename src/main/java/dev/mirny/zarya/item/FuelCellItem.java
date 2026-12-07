package dev.mirny.zarya.item;

import dev.mirny.zarya.common.FuelCellData;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class FuelCellItem extends Item {
    public FuelCellItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        long percent = Math.round(FuelCellData.fuel(stack));
        ChatFormatting colour = percent <= 0 ? ChatFormatting.DARK_GRAY
                : percent < 25 ? ChatFormatting.RED : percent < 60 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
        tooltip.add(Component.literal(String.format(Locale.ROOT, "FUEL: %d%%", percent)).withStyle(colour));
    }
}
