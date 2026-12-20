package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.access.IdTier;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class IdCardItem extends Item {
    private final IdTier tier;

    public IdCardItem(Properties properties, IdTier tier) {
        super(properties);
        this.tier = tier;
    }

    public IdTier tier() {
        return tier;
    }

    public static IdTier tier(ItemStack stack) {
        return stack.getItem() instanceof IdCardItem card ? card.tier : IdTier.NORMAL;
    }

    public static IdCardData data(ItemStack stack) {
        return stack.getOrDefault(ZaryaMod.ID_CARD_DATA.get(), IdCardData.BLANK);
    }

    private static String label(ItemStack stack) {
        return switch (tier(stack)) {
            case SILVER -> "Silver ID Card";
            case GOLD -> "Gold ID Card";
            case CENTCOM -> "Central Command ID Card";
            default -> "ID Card";
        };
    }

    @Override
    public Component getName(ItemStack stack) {
        if (!stack.has(ZaryaMod.ID_CARD_DATA.get())) return Component.literal(label(stack) + " (blank)");
        IdCardData data = data(stack);
        if (data.name().isBlank()) return Component.literal(label(stack) + ": " + data.jobTitle());
        return Component.literal(label(stack) + ": " + data.name() + " (" + data.jobTitle() + ")");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        IdCardData data = data(stack);
        List<String> names = data.accessFlags().stream().map(AccessFlag::displayName).toList();
        tooltip.add(Component.literal("Access: " + (names.isEmpty() ? "none" : String.join(", ", names)))
                .withStyle(ChatFormatting.GRAY));
    }
}
