package dev.mirny.zarya.item;

import dev.mirny.zarya.common.chat.RadioChannel;
import dev.mirny.zarya.common.chat.RadioKeyType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class RadioKeyItem extends Item {
    private final RadioKeyType type;

    public RadioKeyItem(Properties properties, RadioKeyType type) {
        super(properties);
        this.type = type;
    }

    public RadioKeyType type() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Hears: " + channels(type.hears())).withStyle(ChatFormatting.GRAY));
        if (!type.speaks().isEmpty()) {
            tooltip.add(Component.literal("Two-way: " + channels(type.speaks())).withStyle(ChatFormatting.GRAY));
        }
    }

    static String channels(java.util.Collection<RadioChannel> channels) {
        return channels.stream().map(RadioChannel::label).collect(java.util.stream.Collectors.joining(", "));
    }
}
