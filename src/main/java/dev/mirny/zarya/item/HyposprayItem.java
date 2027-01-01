package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ChemStyles;
import dev.mirny.zarya.common.ChemVessel;
import dev.mirny.zarya.common.HypoKind;
import dev.mirny.zarya.common.ServerLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class HyposprayItem extends Item {
    private static final String DOSE = "dose";

    private final HypoKind kind;

    public HyposprayItem(Properties properties, HypoKind kind) {
        super(properties);
        this.kind = kind;
    }

    public HypoKind kind() {
        return kind;
    }

    public static ItemStack vial(ItemStack hypo) {
        return hypo.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }

    public static void load(ItemStack hypo, ItemStack vial) {
        if (vial.isEmpty()) hypo.remove(DataComponents.CONTAINER);
        else hypo.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(vial)));
    }

    private int index(ItemStack hypo) {
        var tag = hypo.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(DOSE) ? Math.floorMod(tag.getInt(DOSE), kind.doses.size()) : kind.usual();
    }

    public double dose(ItemStack hypo) {
        return kind.doses.get(index(hypo));
    }

    public void turn(ItemStack hypo, int steps) {
        int next = Math.floorMod(index(hypo) + steps, kind.doses.size());
        CustomData.update(DataComponents.CUSTOM_DATA, hypo, tag -> tag.putInt(DOSE, next));
    }

    public boolean accepts(ItemStack stack) {
        ChemVessel vessel = ChemItem.of(stack);
        return vessel != null && kind.takes(vessel);
    }

    public static float look(ItemStack hypo) {
        ItemStack vial = vial(hypo);
        ChemVessel vessel = ChemItem.of(vial);
        if (vessel == null) return 0;
        int style = vial.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.DEFAULT).value();
        style = Math.max(0, Math.min(style, ChemStyles.VIAL_NAMES.size() - 1));
        int code = 1 + (vessel == ChemVessel.VIAL_LARGE ? ChemStyles.VIAL_NAMES.size() * 2 : 0) + style * 2 + (ChemItem.mix(vial).contents().isEmpty() ? 0 : 1);
        return code / 64F;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(player.getItemInHand(hand));
        if (!level.isClientSide) ServerLogic.get().hypoUse(player, true);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack hypo, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (!slot.allowModification(player) || hypo.getCount() != 1) return false;
        ItemStack loaded = vial(hypo);
        if (other.isEmpty()) {
            if (action != ClickAction.SECONDARY || loaded.isEmpty()) return false;
            load(hypo, ItemStack.EMPTY);
            access.set(loaded);
            sound(player, false);
        } else {
            if (!accepts(other) || other.getCount() != 1) return false;
            load(hypo, other.copy());
            access.set(loaded);
            sound(player, true);
        }
        slot.setChanged();
        return true;
    }

    private static void sound(Player player, boolean loading) {
        if (!player.level().isClientSide) ServerLogic.get().hypoVial(player, loading);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && level.getGameTime() % ChemItem.PERIOD == 0) tickVial(stack, entity);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.level().isClientSide && entity.level().getGameTime() % ChemItem.PERIOD == 0) tickVial(stack, entity);
        return false;
    }

    private static void tickVial(ItemStack hypo, Entity holder) {
        ItemStack vial = vial(hypo);
        if (vial.isEmpty()) return;
        ItemStack before = vial.copy();
        ServerLogic.get().chemTick(vial, holder);
        if (vial.isEmpty() || !ItemStack.matches(before, vial)) load(hypo, vial);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemStack vial = vial(stack);
        lines.add((vial.isEmpty() ? Component.translatable("item.zarya.hypo_empty")
                : Component.translatable("item.zarya.hypo_loaded", vial.getHoverName(), Math.round(ChemItem.mix(vial).total() * 10) / 10.0)).withStyle(ChatFormatting.GRAY));
        double dose = dose(stack);
        lines.add(Component.translatable("item.zarya.hypo_dose", dose == Math.rint(dose) ? Long.toString((long) dose) : Double.toString(dose)).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.zarya.hypo_clicks").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !before.is(after.getItem());
    }
}
