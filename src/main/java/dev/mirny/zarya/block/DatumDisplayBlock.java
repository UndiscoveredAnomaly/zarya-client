package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DatumDisplayBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, DatumDisplayVariant.MAX_COLS - 1);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, DatumDisplayVariant.MAX_ROWS - 1);

    private static final MapCodec<DatumDisplayBlock> CODEC =
            simpleCodec(properties -> new DatumDisplayBlock(properties, DatumDisplayVariant.W5H3_PANEL));

    private final DatumDisplayVariant variant;

    public DatumDisplayBlock(Properties properties, DatumDisplayVariant variant) {
        super(properties);
        this.variant = variant;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COL, 0).setValue(ROW, 0));
    }

    public DatumDisplayVariant variant() {
        return variant;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, COL, ROW);
    }

    public static Direction rightOf(Direction facing) {
        return facing.getOpposite().getClockWise();
    }

    private static BlockPos cell(BlockPos origin, Direction facing, int col, int row) {
        return origin.relative(rightOf(facing), col).above(row);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        if (variant.centered()) return defaultBlockState().setValue(FACING, facing);

        BlockPos origin = context.getClickedPos();
        Level level = context.getLevel();
        for (int col = 0; col < variant.cols(); col++) {
            for (int row = 0; row < variant.rows(); row++) {
                BlockPos p = cell(origin, facing, col, row);
                if (level.isOutsideBuildHeight(p)) return null;
                if (col == 0 && row == 0) continue;
                if (!level.getBlockState(p).canBeReplaced(context)) return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (variant.centered()) return;
        Direction facing = state.getValue(FACING);
        for (int col = 0; col < variant.cols(); col++) {
            for (int row = 0; row < variant.rows(); row++) {
                if (col == 0 && row == 0) continue;
                level.setBlock(cell(pos, facing, col, row), state.setValue(COL, col).setValue(ROW, row), 3);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !variant.centered()) {
            Direction facing = state.getValue(FACING);
            BlockPos origin = pos.relative(rightOf(facing), -state.getValue(COL)).below(state.getValue(ROW));
            for (int col = 0; col < variant.cols(); col++) {
                for (int row = 0; row < variant.rows(); row++) {
                    BlockPos p = cell(origin, facing, col, row);
                    if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, true);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return DatumDisplayShapes.of(variant, state.getValue(FACING), state.getValue(ROW));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        boolean origin = variant.centered()
                || (state.getValue(COL) == 0 && state.getValue(ROW) == 0);
        return origin ? new DatumDisplayBE(pos, state) : null;
    }
}
