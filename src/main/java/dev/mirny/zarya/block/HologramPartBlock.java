package dev.mirny.zarya.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HologramPartBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public HologramPartBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, RIGHT);
    }

    public static BlockPos centerOf(BlockPos part, BlockState state) {
        return HologramBlock.partPos(part, state.getValue(FACING), !state.getValue(RIGHT));
    }

    private static boolean hasCenter(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState center = level.getBlockState(centerOf(pos, state));
        return center.getBlock() instanceof HologramBlock && center.getValue(HologramBlock.FACING) == state.getValue(FACING);
    }

    public static VoxelShape post(Direction facing, boolean right) {
        double x = right ? 0 : 13;
        return switch (facing) {
            case EAST -> Block.box(13, 0, x, 16, 16, x + 3);
            case SOUTH -> Block.box(13 - x, 0, 13, 16 - x, 16, 16);
            case WEST -> Block.box(0, 0, 13 - x, 3, 16, 16 - x);
            default -> Block.box(x, 0, 0, x + 3, 16, 3);
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return post(state.getValue(FACING), state.getValue(RIGHT));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(level.getBlockState(centerOf(pos, state)).getBlock());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide && hasCenter(level, pos, state)) HologramBlock.refresh(level, centerOf(pos, state));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && hasCenter(level, pos, state)) level.destroyBlock(centerOf(pos, state), !player.isCreative());
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && hasCenter(level, pos, state)) {
            level.destroyBlock(centerOf(pos, state), false);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
