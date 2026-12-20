package dev.mirny.zarya.item;

import dev.mirny.zarya.block.CrateBE;
import dev.mirny.zarya.block.CrateBlock;
import dev.mirny.zarya.common.CrateStamp;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

public class StampItem extends Item {
    private final CrateStamp kind;

    public StampItem(Properties properties, CrateStamp kind) {
        super(properties);
        this.kind = kind;
    }

    public CrateStamp kind() {
        return kind;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (!(state.getBlock() instanceof CrateBlock) || state.getValue(CrateBlock.OPEN)) return InteractionResult.PASS;
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CrateBE be && be.stamp() == CrateStamp.NONE) be.setStamp(kind);
        return InteractionResult.SUCCESS;
    }
}
