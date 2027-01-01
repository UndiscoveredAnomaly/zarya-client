package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlowDiagramBlock extends HorizontalDirectionalBlock {
    public static final int ROWS = 2;
    public static final int MAX_COLS = 4;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, MAX_COLS - 1);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, ROWS - 1);

    private static final MapCodec<FlowDiagramBlock> CODEC = simpleCodec(properties -> new FlowDiagramBlock(properties, MAX_COLS));
    private static final VoxelShape NORTH = Block.box(0, 0, 15, 16, 16, 16);
    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 16, 1);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 1, 16, 16);
    private static final VoxelShape WEST = Block.box(15, 0, 0, 16, 16, 16);

    private final int cols;

    public FlowDiagramBlock(Properties properties, int cols) {
        super(properties);
        this.cols = cols;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COL, 0).setValue(ROW, 0));
    }

    public int cols() {
        return cols;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, COL, ROW);
    }

    private static BlockPos cell(BlockPos origin, Direction facing, int col, int row) {
        return origin.relative(facing.getOpposite().getClockWise(), col).above(row);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite();
        BlockPos origin = context.getClickedPos();
        Level level = context.getLevel();
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < ROWS; row++) {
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
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < ROWS; row++) {
                if (col == 0 && row == 0) continue;
                level.setBlock(cell(pos, state.getValue(FACING), col, row), state.setValue(COL, col).setValue(ROW, row), 3);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            BlockPos origin = cell(pos, facing, -state.getValue(COL), -state.getValue(ROW));
            for (int col = 0; col < cols; col++) {
                for (int row = 0; row < ROWS; row++) {
                    BlockPos p = cell(origin, facing, col, row);
                    BlockState there = level.getBlockState(p);
                    if (!p.equals(pos) && there.is(this) && there.getValue(FACING) == facing && there.getValue(COL) == col && there.getValue(ROW) == row) level.destroyBlock(p, true);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }
}
