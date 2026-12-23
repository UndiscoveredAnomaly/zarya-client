package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.item.CrossingHologramItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HologramBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<HologramLook> LOOK = EnumProperty.create("look", HologramLook.class);

    private final boolean crossing;
    private final MapCodec<HologramBlock> codec;

    public HologramBlock(Properties properties, boolean crossing) {
        super(properties);
        this.crossing = crossing;
        this.codec = simpleCodec(p -> new HologramBlock(p, crossing));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LOOK, HologramLook.OFF));
    }

    public boolean crossing() {
        return crossing;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LOOK);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        for (boolean right : new boolean[]{false, true}) {
            BlockPos part = partPos(context.getClickedPos(), facing, right);
            if (!level.getWorldBorder().isWithinBounds(part) || !level.getBlockState(part).canBeReplaced(context)) return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    public static BlockPos partPos(BlockPos center, Direction facing, boolean right) {
        return center.relative(right ? facing.getCounterClockWise() : facing.getClockWise());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        Direction facing = state.getValue(FACING);
        BlockState part = ZaryaMod.HOLOGRAM_PART.get().defaultBlockState().setValue(HologramPartBlock.FACING, facing);
        level.setBlock(partPos(pos, facing, false), part.setValue(HologramPartBlock.RIGHT, false), Block.UPDATE_ALL);
        level.setBlock(partPos(pos, facing, true), part.setValue(HologramPartBlock.RIGHT, true), Block.UPDATE_ALL);
        if (crossing && level.getBlockEntity(pos) instanceof HologramBE be) {
            be.setSpots(CrossingHologramItem.spots(stack));
            ServerLogic.get().crossingLoaded(level, pos, be);
        }
        refresh(level, pos);
    }

    public static void refresh(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof HologramBlock)) return;
        Direction facing = state.getValue(FACING);
        int signal = Math.max(level.getBestNeighborSignal(pos), Math.max(
                level.getBestNeighborSignal(partPos(pos, facing, false)), level.getBestNeighborSignal(partPos(pos, facing, true))));
        HologramLook look = HologramLook.ofSignal(signal);
        if (level.getBlockEntity(pos) instanceof HologramBE be) look = look.max(be.trainLook());
        if (state.getValue(LOOK) != look) level.setBlock(pos, state.setValue(LOOK, look), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide) refresh(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (crossing) ServerLogic.get().crossingRemoved(level, pos);
            Direction facing = state.getValue(FACING);
            for (boolean right : new boolean[]{false, true}) {
                BlockPos part = partPos(pos, facing, right);
                BlockState there = level.getBlockState(part);
                if (there.getBlock() instanceof HologramPartBlock && HologramPartBlock.centerOf(part, there).equals(pos)) {
                    level.setBlock(part, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HologramBE(pos, state);
    }
}
