package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ChemVessel;
import dev.mirny.zarya.common.ServerLogic;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class PillBottleItem extends Item implements Pouch {
    public static final int CAPACITY = 18;

    public PillBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    public int rows() {
        return CAPACITY / 9;
    }

    @Override
    public int perSlot() {
        return 1;
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return ChemItem.of(stack) == ChemVessel.PILL;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) ServerLogic.get().openPouch(player, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Map<String, Integer> pills = new LinkedHashMap<>();
        int count = 0;
        for (ItemStack pill : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
            pills.merge(pill.getHoverName().getString(), pill.getCount(), Integer::sum);
            count += pill.getCount();
        }
        lines.add(Component.translatable("item.zarya.pill_bottle_count", count, CAPACITY).withStyle(ChatFormatting.GRAY));
        pills.forEach((name, n) -> lines.add(Component.literal(n + " x " + name).withStyle(ChatFormatting.DARK_GRAY)));
    }
}
