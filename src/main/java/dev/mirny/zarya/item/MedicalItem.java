package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.MedicalSupply;
import dev.mirny.zarya.common.OrganState;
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

public class MedicalItem extends Item {
    private static final int CHECK_TICKS = 20;

    private final MedicalSupply supply;

    public MedicalItem(Properties properties, MedicalSupply supply) {
        super(properties);
        this.supply = supply;
    }

    public MedicalSupply supply() {
        return supply;
    }

    public static MedicalSupply of(ItemStack stack) {
        return stack.getItem() instanceof MedicalItem item ? item.supply : null;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) ServerLogic.get().medicalUse(player, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (supply.organ() && !level.isClientSide && holder.tickCount % CHECK_TICKS == 0) ServerLogic.get().organ(stack, level);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (supply.organ() && !entity.level().isClientSide && entity.tickCount % CHECK_TICKS == 0) {
            ItemStack now = stack.copy();
            ServerLogic.get().organ(now, entity.level());
            if (!ItemStack.isSameItemSameComponents(now, stack)) entity.setItem(now);
        }
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack now, boolean slotChanged) {
        return supply.organ() ? slotChanged || !ItemStack.isSameItem(before, now) : super.shouldCauseReequipAnimation(before, now, slotChanged);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (!supply.organ()) return;
        lines.add(Component.literal("Damage " + stack.getDamageValue() + " / " + stack.getMaxDamage()).withStyle(ChatFormatting.GRAY));
        OrganState state = stack.get(ZaryaMod.ORGAN_STATE.get());
        if (state != null && state.repaired()) lines.add(Component.literal("Already repaired once").withStyle(ChatFormatting.GRAY));
    }
}
