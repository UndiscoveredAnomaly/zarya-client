package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class SealAuthBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final MapCodec<SealAuthBlock> CODEC = simpleCodec(properties -> new SealAuthBlock(properties, 0));

    private final int index;

    public SealAuthBlock(Properties properties, int index) {
        super(properties);
        this.index = index;
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        update(state, level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        update(state, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!level.isClientSide && !next.is(this) && state.getValue(POWERED)) SealLinks.input(level.getServer(), index, false);
        super.onRemove(state, level, pos, next, moved);
    }

    private void update(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide) return;
        boolean on = level.hasNeighborSignal(pos);
        if (on != state.getValue(POWERED)) level.setBlock(pos, state.setValue(POWERED, on), Block.UPDATE_CLIENTS);
        SealLinks.input(level.getServer(), index, on);
    }
}
