package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ChemVessel;
import dev.mirny.zarya.common.ServerLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class ChemKitItem extends Item implements Pouch {
    public ChemKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public int rows() {
        return 1;
    }

    @Override
    public int perSlot() {
        return Item.DEFAULT_MAX_STACK_SIZE;
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems() && ChemItem.of(stack) != ChemVessel.CHEM_CANISTER;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) ServerLogic.get().openPouch(player, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && !stack.has(DataComponents.CONTAINER)) ServerLogic.get().packKit(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        for (ItemStack in : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
            lines.add(in.getHoverName().copy().withStyle(ChatFormatting.GRAY));
        }
    }
}
