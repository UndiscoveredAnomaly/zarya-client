package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ServerLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class CrossingHologramItem extends BlockItem {
    public static final int SPOTS_PER_TRACK = 3;
    public static final TagKey<Block> TRACKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "tracks"));

    private static final String SPOTS = "crossing_spots";
    private static final String DIMENSION = "crossing_dimension";

    public CrossingHologramItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static long[] spots(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLongArray(SPOTS);
    }

    public static String dimension(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(DIMENSION);
    }

    public static void setSpots(ItemStack stack, Level level, long[] spots) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(SPOTS);
            tag.remove(DIMENSION);
            if (spots.length == 0) return;
            tag.putLongArray(SPOTS, spots);
            tag.putString(DIMENSION, level.dimension().location().toString());
        });
    }

    public static boolean ready(ItemStack stack, Level level) {
        int count = spots(stack).length;
        return count > 0 && count % SPOTS_PER_TRACK == 0 && dimension(stack).equals(level.dimension().location().toString());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        InteractionResult picked = ServerLogic.get().crossingPick(context);
        if (picked != InteractionResult.PASS) return picked;
        ItemStack stack = context.getItemInHand();
        boolean clearing = context.getPlayer() != null && context.getPlayer().isShiftKeyDown() && spots(stack).length > 0;
        if (level.isClientSide && (clearing || level.getBlockState(context.getClickedPos()).is(TRACKS))) return InteractionResult.SUCCESS;
        return ready(stack, level) ? super.useOn(context) : InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        int count = spots(stack).length;
        if (count > 0) lines.add(Component.literal("Tracks picked: " + count / SPOTS_PER_TRACK).withStyle(ChatFormatting.GRAY));
        else lines.add(Component.literal("Click a track: yellow, red, then off").withStyle(ChatFormatting.GRAY));
    }
}
