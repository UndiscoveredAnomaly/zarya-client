package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.IdCardData;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class IdCardItem extends Item {
    public IdCardItem(Properties properties) {
        super(properties);
    }

    public static IdCardData data(ItemStack stack) {
        return stack.getOrDefault(ZaryaMod.ID_CARD_DATA.get(), IdCardData.BLANK);
    }

    @Override
    public Component getName(ItemStack stack) {
        if (!stack.has(ZaryaMod.ID_CARD_DATA.get())) return Component.literal("ID Card (blank)");
        IdCardData data = data(stack);
        return Component.literal("ID Card: " + data.name() + " (" + data.jobTitle() + ")");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        IdCardData data = data(stack);
        List<String> names = data.accessFlags().stream().map(AccessFlag::displayName).toList();
        tooltip.add(Component.literal("Access: " + (names.isEmpty() ? "none" : String.join(", ", names)))
                .withStyle(ChatFormatting.GRAY));
    }
}
