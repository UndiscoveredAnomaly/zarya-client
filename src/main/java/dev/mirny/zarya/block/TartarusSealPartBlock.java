package dev.mirny.zarya.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TartarusSealPartBlock extends Block {
    public static final IntegerProperty Z_PART = IntegerProperty.create("z", 0, TartarusSealGeometry.WIDTH - 1);
    public static final IntegerProperty Y_PART = IntegerProperty.create("y", 0, TartarusSealGeometry.HEIGHT - 1);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public TartarusSealPartBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(Z_PART, 0).setValue(Y_PART, 0).setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(Z_PART, Y_PART, FACING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public static BlockPos controllerOf(BlockPos part, BlockState state) {
        return TartarusSealBlock.controllerPos(part, state.getValue(FACING), state.getValue(Z_PART), state.getValue(Y_PART));
    }

    @Override
    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return new net.minecraft.world.item.ItemStack(dev.mirny.zarya.ZaryaMod.TARTARUS_SEAL_ITEM.get());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level.isClientSide) return;
        if (new TartarusSealGeometry.Cell(state.getValue(Z_PART), state.getValue(Y_PART)).isPlug()) return;
        if (level.getBlockEntity(controllerOf(pos, state)) instanceof TartarusSealBE be) {
            be.partInput(level, pos.asLong(), level.hasNeighborSignal(pos));
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (!level.isClientSide) {
            BlockPos controller = controllerOf(pos, state);
            if (level.getBlockState(controller).getBlock() instanceof TartarusSealBlock) {
                level.destroyBlock(controller, !player.isCreative());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
