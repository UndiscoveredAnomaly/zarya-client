package dev.mirny.zarya.item;

import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.FuelCellData;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class FuelCellItem extends Item {
    private final CellType type;

    public FuelCellItem(Properties properties, CellType type) {
        super(properties);
        this.type = type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        long percent = Math.round(FuelCellData.fuel(stack));
        Style style = type == null || percent <= 0 ? Style.EMPTY.withColor(ChatFormatting.DARK_GRAY) : Style.EMPTY.withColor(TextColor.fromRgb(type.rgb));
        tooltip.add(Component.literal(String.format(Locale.ROOT, "FUEL: %d%%", percent)).withStyle(style));
    }
}
