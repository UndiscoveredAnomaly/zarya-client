package dev.mirny.zarya.item;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.common.ToolKind;
import dev.mirny.zarya.common.ToolUse;
import dev.mirny.zarya.common.WelderFuel;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

public class ToolItem extends Item {
    public static final TagKey<Block> PRYABLE_DOORS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "pryable_doors"));

    private static final int FUEL_COLOUR = 0xFFA500;

    private final ToolKind kind;

    public ToolItem(Properties properties, ToolKind kind) {
        super(properties);
        this.kind = kind;
    }

    public ToolKind kind() {
        return kind;
    }

    public static int mode(ItemStack stack) {
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return data == null ? 0 : data.value();
    }

    public static boolean does(ItemStack stack, ToolUse use) {
        return stack.getItem() instanceof ToolItem tool && tool.kind.does(use, mode(stack));
    }

    public static boolean welder(ItemStack stack) {
        return stack.getItem() instanceof ToolItem tool && tool.kind.fuel() > 0;
    }

    public static WelderFuel fuel(ItemStack stack) {
        int capacity = stack.getItem() instanceof ToolItem tool ? tool.kind.fuel() : 0;
        return stack.getOrDefault(ZaryaMod.WELDER_FUEL.get(), WelderFuel.full(capacity));
    }

    public static void refill(ItemStack stack) {
        if (stack.getItem() instanceof ToolItem tool) stack.set(ZaryaMod.WELDER_FUEL.get(), WelderFuel.full(tool.kind.fuel()));
    }

    public static void spendFuel(ItemStack stack, Level level, BlockPos pos) {
        if (!welder(stack)) return;
        store(stack, fuel(stack).spend(), level, pos);
    }

    private static boolean second(ItemStack stack, Level level, BlockPos pos) {
        if (level.isClientSide || !welder(stack) || level.getGameTime() % 20 != 0) return false;
        ToolKind kind = ((ToolItem) stack.getItem()).kind;
        WelderFuel before = fuel(stack);
        WelderFuel after = before.second(mode(stack) == 1, kind.regenerates(), kind.fuel());
        if (after.equals(before)) return false;
        store(stack, after, level, pos);
        return true;
    }

    private static void store(ItemStack stack, WelderFuel fuel, Level level, BlockPos pos) {
        stack.set(ZaryaMod.WELDER_FUEL.get(), fuel);
        if (!fuel.empty() || mode(stack) == 0) return;
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(0));
        level.playSound(null, pos, ModSounds.tool("welder_off"), SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        second(stack, level, entity.blockPosition());
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        ItemStack changed = stack.copy();
        if (second(changed, entity.level(), entity.blockPosition())) entity.setItem(changed);
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem() || mode(oldStack) != mode(newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        if (kind.fuel() == 0) return;
        WelderFuel fuel = fuel(stack);
        lines.add(Component.translatable("item.zarya.welder.fuel", fuel.units(), kind.fuel(), fuel.percent(kind.fuel()))
                .withColor(FUEL_COLOUR));
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return level.getBlockState(pos).getBlock() instanceof MachineBlock
                && (does(stack, ToolUse.SCREW) || does(stack, ToolUse.WRENCH));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        boolean forcing = does(context.getItemInHand(), ToolUse.PRY)
                && context.getLevel().getBlockState(context.getClickedPos()).is(PRYABLE_DOORS);
        return forcing ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!kind.switches() || !player.isSecondaryUseActive()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            int mode = mode(stack) == 0 ? 1 : 0;
            if (mode == 1 && kind.fuel() > 0 && fuel(stack).empty()) {
                player.displayClientMessage(Component.translatable("item.zarya.welder.no_fuel"), true);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(mode));
            level.playSound(null, player.blockPosition(), ModSounds.tool(switch (kind.switchSound) {
                case "welder" -> mode == 1 ? "welder_on" : "welder_off";
                case "drill" -> "change_drill";
                default -> "change_jaws";
            }), SoundSource.PLAYERS, 0.8F, 1.0F);
            player.displayClientMessage(Component.translatable("item.zarya." + kind.id + ".mode" + mode), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
