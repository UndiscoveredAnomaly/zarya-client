package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MrsaBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty I = IntegerProperty.create("i", 0, MrsaShapes.WIDTH - 1);
    public static final IntegerProperty J = IntegerProperty.create("j", 0, MrsaShapes.HEIGHT - 1);
    public static final IntegerProperty K = IntegerProperty.create("k", 0, MrsaShapes.DEPTH - 1);

    private static final MapCodec<MrsaBlock> CODEC = simpleCodec(properties -> new MrsaBlock(properties, 0));

    private final int index;

    public MrsaBlock(Properties properties, int index) {
        super(properties);
        this.index = index;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(I, MrsaShapes.ANCHOR_I)
                .setValue(J, MrsaShapes.ANCHOR_J).setValue(K, MrsaShapes.ANCHOR_K));
    }

    public int index() {
        return index;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, I, J, K);
    }

    private static boolean isAnchor(BlockState state) {
        return state.getValue(I) == MrsaShapes.ANCHOR_I && state.getValue(J) == MrsaShapes.ANCHOR_J
                && state.getValue(K) == MrsaShapes.ANCHOR_K;
    }

    public static BlockPos anchorOf(BlockPos pos, BlockState state) {
        return MrsaShapes.anchorOf(pos, MrsaShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J),
                state.getValue(K));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        int quarter = MrsaShapes.quarterTurns(facing);
        BlockPos anchor = context.getClickedPos();
        Level level = context.getLevel();
        for (int[] c : MrsaShapes.cells()) {
            BlockPos p = MrsaShapes.cellPos(anchor, quarter, c[0], c[1], c[2]);
            if (level.isOutsideBuildHeight(p)) return null;
            if (p.equals(anchor)) continue;
            if (!level.getBlockState(p).canBeReplaced(context)) return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        int quarter = MrsaShapes.quarterTurns(state.getValue(FACING));
        for (int[] c : MrsaShapes.cells()) {
            BlockPos p = MrsaShapes.cellPos(pos, quarter, c[0], c[1], c[2]);
            if (p.equals(pos)) continue;
            level.setBlock(p, state.setValue(I, c[0]).setValue(J, c[1]).setValue(K, c[2]), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            int quarter = MrsaShapes.quarterTurns(state.getValue(FACING));
            BlockPos anchor = anchorOf(pos, state);
            for (int[] c : MrsaShapes.cells()) {
                BlockPos p = MrsaShapes.cellPos(anchor, quarter, c[0], c[1], c[2]);
                if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, true);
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
        return MrsaShapes.of(MrsaShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J), state.getValue(K));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isAnchor(state) ? new MrsaBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? createTickerHelper(type, ZaryaMod.MRSA_BE.get(), (lv, p, st, be) -> ClientLogic.get().mrsaTick(be))
                : createTickerHelper(type, ZaryaMod.MRSA_BE.get(), MrsaBE::serverTick);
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
        int quarter = MrsaShapes.quarterTurns(state.getValue(FACING));
        BlockPos anchor = anchorOf(pos, state);
        if (!MrsaShapes.overHatch(MrsaShapes.toModel(anchor, quarter, hit.getLocation()))) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(anchor) instanceof MrsaBE be)) return InteractionResult.PASS;

        return ServerLogic.get().mrsaUse(this, be, level, pos, player, stack);
    }
}
