package dev.mirny.zarya.item;

import dev.mirny.zarya.block.CoreBlock;
import dev.mirny.zarya.common.ColumnShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CoreColumnItem extends BlockItem {
    private final boolean upper;

    public CoreColumnItem(Block block, Properties properties, boolean upper) {
        super(block, properties);
        this.upper = upper;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockState(context.getClickedPos()).getBlock() instanceof CoreBlock)) return super.useOn(context);
        BlockPos to = context.getClickedPos().above(upper ? ColumnShape.DISTANCE : -ColumnShape.DISTANCE);
        if (level.isOutsideBuildHeight(to)) return refuse(context, "It would be outside the world at " + to.toShortString() + ".");
        BlockState there = level.getBlockState(to);
        if (!there.canBeReplaced()) return refuse(context, there.getBlock().getName().getString() + " is in the way at " + to.toShortString() + ".");
        return place(BlockPlaceContext.at(new BlockPlaceContext(context), to, upper ? Direction.DOWN : Direction.UP));
    }

    private static InteractionResult refuse(UseOnContext context, String why) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide) context.getPlayer().displayClientMessage(Component.literal(why), true);
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
