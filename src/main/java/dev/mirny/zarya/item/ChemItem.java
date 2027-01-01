package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ChemMix;
import dev.mirny.zarya.common.ChemVessel;
import dev.mirny.zarya.common.ServerLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ChemItem extends Item {
    public static final int PERIOD = 5;

    private final ChemVessel vessel;

    public ChemItem(Properties properties, ChemVessel vessel) {
        super(properties);
        this.vessel = vessel;
    }

    public ChemVessel vessel() {
        return vessel;
    }

    public static ChemVessel of(ItemStack stack) {
        return stack.getItem() instanceof ChemItem item ? item.vessel : null;
    }

    public static ChemMix mix(ItemStack stack) {
        return stack.getOrDefault(ZaryaMod.CHEM_MIX.get(), ChemMix.EMPTY);
    }

    public static double fill(ItemStack stack) {
        ChemVessel vessel = of(stack);
        return vessel == null ? 0 : Math.min(1, mix(stack).total() / vessel.capacity);
    }

    @Override
    public Component getName(ItemStack stack) {
        String label = mix(stack).label();
        return label.isEmpty() ? super.getName(stack) : Component.translatable("item.zarya.chem_labelled", super.getName(stack), label);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.zarya.chem_volume", Math.round(mix(stack).total() * 10) / 10.0, vessel.capacity).withStyle(ChatFormatting.GRAY));
        if (vessel.injector()) lines.add(Component.translatable(mix(stack).contents().isEmpty() ? "item.zarya.injector_spent" : "item.zarya.injector_loaded").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !before.is(after.getItem());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(player.getItemInHand(hand));
        if (!level.isClientSide) ServerLogic.get().chemUse(player);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && level.getGameTime() % PERIOD == 0) ServerLogic.get().chemTick(stack, entity);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.level().isClientSide && entity.level().getGameTime() % PERIOD == 0) ServerLogic.get().chemTick(stack, entity);
        return false;
    }
}
