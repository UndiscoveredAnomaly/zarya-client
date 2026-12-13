package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class TartarusSealBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final MapCodec<TartarusSealBlock> CODEC = simpleCodec(TartarusSealBlock::new);

    public TartarusSealBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    public static BlockPos cellPos(BlockPos controller, Direction facing, int z, int y) {
        return controller.relative(facing.getClockWise(), z - TartarusSealGeometry.CONTROLLER_Z).above(y);
    }

    public static BlockPos controllerPos(BlockPos part, Direction facing, int z, int y) {
        return part.relative(facing.getClockWise(), TartarusSealGeometry.CONTROLLER_Z - z).below(y);
    }

    public static BlockState partState(Direction facing, int z, int y) {
        return ZaryaMod.TARTARUS_SEAL_PART.get().defaultBlockState()
                .setValue(TartarusSealPartBlock.Z_PART, z)
                .setValue(TartarusSealPartBlock.Y_PART, y)
                .setValue(TartarusSealPartBlock.FACING, facing);
    }

    public static boolean isController(TartarusSealGeometry.Cell cell) {
        return cell.z() == TartarusSealGeometry.CONTROLLER_Z && cell.y() == 0;
    }

    public static void fill(Level level, BlockPos controller, Direction facing) {
        for (TartarusSealGeometry.Cell cell : TartarusSealGeometry.cells()) {
            if (isController(cell)) continue;
            BlockPos target = cellPos(controller, facing, cell.z(), cell.y());
            BlockState current = level.getBlockState(target);
            if (current.canBeReplaced() || current.getBlock() instanceof TartarusSealPartBlock) {
                level.setBlock(target, partState(facing, cell.z(), cell.y()), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void clear(Level level, BlockPos controller, Direction facing) {
        for (TartarusSealGeometry.Cell cell : TartarusSealGeometry.cells()) {
            if (isController(cell)) continue;
            BlockPos target = cellPos(controller, facing, cell.z(), cell.y());
            if (level.getBlockState(target).getBlock() instanceof TartarusSealPartBlock) {
                level.setBlock(target, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) clear(level, pos, state.getValue(FACING));
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level.isClientSide) return;
        if (level.getBlockEntity(pos) instanceof TartarusSealBE be) be.controllerInput(level, level.hasNeighborSignal(pos));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TartarusSealBE(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ZaryaMod.TARTARUS_SEAL_BE.get(), TartarusSealBE::serverTick);
    }
}
