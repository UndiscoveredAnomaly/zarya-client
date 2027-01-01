package dev.mirny.zarya.block;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class DeskBlock extends BaseEntityBlock {
    public static final int WIDTH = 2;
    public static final int HEIGHT = 2;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, WIDTH - 1);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, HEIGHT - 1);

    protected DeskBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COL, 0).setValue(ROW, 0));
    }

    protected void dropContents(Level level, BlockPos origin) {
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
        BlockPos origin = context.getClickedPos();
        Level level = context.getLevel();
        for (int col = 0; col < WIDTH; col++) {
            for (int row = 0; row < HEIGHT; row++) {
                if (col == 0 && row == 0) continue;
                BlockPos p = cell(origin, facing, col, row);
                if (level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced(context)) return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing).setValue(COL, 0).setValue(ROW, 0);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = state.getValue(FACING);
        for (int col = 0; col < WIDTH; col++) {
            for (int row = 0; row < HEIGHT; row++) {
                if (col == 0 && row == 0) continue;
                level.setBlock(cell(pos, facing, col, row), state.setValue(COL, col).setValue(ROW, row), 3);
            }
        }
    }

    public static BlockPos originOf(BlockState state, BlockPos pos) {
        return pos.relative(rightOf(state.getValue(FACING)), -state.getValue(COL)).below(state.getValue(ROW));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            BlockPos origin = originOf(state, pos);
            if (!level.isClientSide) dropContents(level, origin);
            for (int col = 0; col < WIDTH; col++) {
                for (int row = 0; row < HEIGHT; row++) {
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

    private static VoxelShape rotated(Direction facing, double x0, double y0, double z0, double x1, double y1, double z1) {
        return switch (facing) {
            case SOUTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case EAST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case WEST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> Block.box(x0, y0, z0, x1, y1, z1);
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (state.getValue(ROW) == 0) {
            return Shapes.or(rotated(facing, 0, 0, 5, 16, 16, 16), rotated(facing, 0, 13, 0, 16, 16, 5));
        }
        return rotated(facing, 0, 0, 4, 16, 15, 14);
    }

    public static double[] modelPoint(BlockState state, BlockPos pos, Vec3 hit) {
        Direction facing = state.getValue(FACING);
        double lx = (hit.x - pos.getX()) * 16;
        double ly = (hit.y - pos.getY()) * 16;
        double lz = (hit.z - pos.getZ()) * 16;
        double depth = switch (facing) {
            case SOUTH -> 16 - lz;
            case EAST -> 16 - lx;
            case WEST -> lx;
            default -> lz;
        };
        Direction left = facing.getClockWise();
        double axis = left.getAxis() == Direction.Axis.X ? lx : lz;
        double along = left.getAxisDirection() == Direction.AxisDirection.POSITIVE ? axis : 16 - axis;
        return new double[]{along + 16.0 * (1 - state.getValue(COL)), ly + 16.0 * state.getValue(ROW), depth};
    }
}
