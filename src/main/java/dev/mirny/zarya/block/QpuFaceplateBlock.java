package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class QpuFaceplateBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final int CHECK_TICKS = 40;

    public QpuFaceplateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> Block.box(0, 0, 15, 16, 16, 16);
            case SOUTH -> Block.box(0, 0, 0, 16, 16, 1);
            case EAST -> Block.box(0, 0, 0, 1, 16, 16);
            default -> Block.box(15, 0, 0, 16, 16, 16);
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this)) level.scheduleTick(pos, this, CHECK_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (findMount(level, pos, state.getValue(FACING)) == null) level.removeBlock(pos, false);
        else level.scheduleTick(pos, this, CHECK_TICKS);
    }

    public static BlockPos[] ringCells(BlockPos mount, Direction facing) {
        int[][] offsets = QpuFaceplate.ringOffsets(facing.getStepX(), facing.getStepZ());
        BlockPos[] cells = new BlockPos[offsets.length];
        for (int i = 0; i < offsets.length; i++) cells[i] = mount.offset(offsets[i][0], offsets[i][1], offsets[i][2]);
        return cells;
    }

    public static BlockPos findMount(LevelAccessor level, BlockPos filler, Direction facing) {
        BlockPos behind = filler.relative(facing.getOpposite());
        boolean alongZ = facing.getAxis() == Direction.Axis.Z;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos at = behind.offset(alongZ ? a : 0, b, alongZ ? 0 : a);
                BlockState state = level.getBlockState(at);
                if (state.getBlock() instanceof QpuMountBlock && state.getValue(QpuMountBlock.FACING) == facing) return at;
            }
        }
        return null;
    }

    public static void ensure(Level level, BlockPos mount, Direction facing) {
        BlockState filler = ZaryaMod.QPU_FACEPLATE.get().defaultBlockState().setValue(FACING, facing);
        for (BlockPos cell : ringCells(mount, facing)) {
            if (level.isLoaded(cell) && level.getBlockState(cell).isAir()) level.setBlock(cell, filler, 3);
        }
    }

    public static void clear(Level level, BlockPos mount, Direction facing) {
        for (BlockPos cell : ringCells(mount, facing)) {
            if (!level.isLoaded(cell)) continue;
            BlockState state = level.getBlockState(cell);
            if (state.getBlock() instanceof QpuFaceplateBlock && state.getValue(FACING) == facing && findMount(level, cell, facing) == null) {
                level.removeBlock(cell, false);
            }
        }
    }
}
