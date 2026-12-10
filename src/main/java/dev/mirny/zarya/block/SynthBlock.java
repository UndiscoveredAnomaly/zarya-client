package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SynthBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty X = IntegerProperty.create("x", 0, SynthShapes.X_CELLS - 1);
    public static final IntegerProperty Y = IntegerProperty.create("y", 0, SynthShapes.Y_CELLS - 1);
    public static final IntegerProperty Z = IntegerProperty.create("z", 0, SynthShapes.Z_CELLS - 1);
    public static final IntegerProperty MODE = IntegerProperty.create("mode", 0, 2);

    private static final MapCodec<SynthBlock> CODEC = simpleCodec(SynthBlock::new);

    public SynthBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(X, SynthShapes.ANCHOR_X)
                .setValue(Y, SynthShapes.ANCHOR_Y).setValue(Z, SynthShapes.ANCHOR_Z).setValue(MODE, SynthShapes.CLOSED));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, X, Y, Z, MODE);
    }

    public static boolean isAnchor(BlockState state) {
        return state.getValue(X) == SynthShapes.ANCHOR_X && state.getValue(Y) == SynthShapes.ANCHOR_Y
                && state.getValue(Z) == SynthShapes.ANCHOR_Z;
    }

    public static int quarter(BlockState state) {
        return SynthShapes.quarter(state.getValue(FACING));
    }

    public static BlockPos anchorOf(BlockPos pos, BlockState state) {
        return SynthShapes.anchorOf(pos, quarter(state), state.getValue(X), state.getValue(Y), state.getValue(Z));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        int quarter = SynthShapes.quarter(facing);
        BlockPos anchor = context.getClickedPos();
        Level level = context.getLevel();
        for (int[] c : SynthShapes.cells()) {
            BlockPos p = SynthShapes.cellPos(anchor, quarter, c[0], c[1], c[2]);
            if (level.isOutsideBuildHeight(p)) return null;
            if (p.equals(anchor)) continue;
            if (!level.getBlockState(p).canBeReplaced(context)) return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        int quarter = quarter(state);
        for (int[] c : SynthShapes.cells()) {
            BlockPos p = SynthShapes.cellPos(pos, quarter, c[0], c[1], c[2]);
            if (p.equals(pos)) continue;
            level.setBlock(p, state.setValue(X, c[0]).setValue(Y, c[1]).setValue(Z, c[2]), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            int quarter = quarter(state);
            BlockPos anchor = anchorOf(pos, state);
            for (int[] c : SynthShapes.cells()) {
                BlockPos p = SynthShapes.cellPos(anchor, quarter, c[0], c[1], c[2]);
                if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, isAnchor(state) || p.equals(anchor));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return isAnchor(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SynthShapes.outline(quarter(state), state.getValue(MODE), state.getValue(X), state.getValue(Y), state.getValue(Z));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SynthShapes.collision(quarter(state), state.getValue(MODE), state.getValue(X), state.getValue(Y), state.getValue(Z));
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isAnchor(state) ? new SynthBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!isAnchor(state)) return null;
        return level.isClientSide
                ? createTickerHelper(type, ZaryaMod.SYNTH_BE.get(), (l, p, s, be) -> ClientLogic.get().synthTick(l, p, s))
                : createTickerHelper(type, ZaryaMod.SYNTH_BE.get(), (l, p, s, be) -> ServerLogic.get().synthTick(l, p, s, be));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        InteractionResult result = interact(state, level, pos, player, hit, stack);
        return result == InteractionResult.PASS ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return interact(state, level, pos, player, hit, player.getMainHandItem());
    }

    private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit, ItemStack stack) {
        BlockPos anchor = anchorOf(pos, state);
        Vec3 model = SynthShapes.toModel(anchor, quarter(state), hit.getLocation());
        if (!SynthShapes.onChip(model) && !SynthShapes.onDoor(model)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(anchor) instanceof SynthBE be)) return InteractionResult.PASS;
        return ServerLogic.get().synthUse(be, level, anchor, player, stack, model.x, model.y, model.z);
    }
}
