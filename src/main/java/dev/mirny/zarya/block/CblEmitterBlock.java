package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

public class CblEmitterBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final int WIDTH = 3;
    public static final int HEIGHT = 8;
    public static final int DEPTH = 8;
    public static final IntegerProperty I = IntegerProperty.create("i", 0, WIDTH - 1);
    public static final IntegerProperty J = IntegerProperty.create("j", 0, HEIGHT - 1);
    public static final IntegerProperty K = IntegerProperty.create("k", 0, DEPTH - 1);

    private static final String BOXES = "/data/zarya/cbl/emitter_boxes.txt";
    public static final GridShapes UP = new GridShapes(new GridFootprint(BOXES, WIDTH, HEIGHT, DEPTH, 1, 1, 1, false));
    public static final GridShapes DOWN = new GridShapes(new GridFootprint(BOXES, WIDTH, HEIGHT, DEPTH, 1, 6, 1, true));

    private static final MapCodec<CblEmitterBlock> CODEC = simpleCodec(properties -> new CblEmitterBlock(properties, 0));

    private final int index;
    private final boolean above;

    public CblEmitterBlock(Properties properties, int index) {
        super(properties);
        this.index = index;
        this.above = ReactorConstants.BREAKER_CODES[index].charAt(1) == 'U';
        GridFootprint fp = footprint();
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(I, fp.anchorI).setValue(J, fp.anchorJ)
                .setValue(K, fp.anchorK));
    }

    public int index() {
        return index;
    }

    public boolean above() {
        return above;
    }

    public GridShapes shapes() {
        return above ? UP : DOWN;
    }

    public GridFootprint footprint() {
        return shapes().footprint();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, I, J, K);
    }

    private boolean isAnchor(BlockState state) {
        return footprint().isAnchor(state.getValue(I), state.getValue(J), state.getValue(K));
    }

    private BlockPos anchorOf(BlockPos pos, BlockState state) {
        return shapes().anchorOf(pos, GridShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J), state.getValue(K));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        int quarter = GridShapes.quarterTurns(facing);
        BlockPos anchor = context.getClickedPos();
        Level level = context.getLevel();
        for (int[] c : footprint().cells()) {
            BlockPos p = shapes().cellPos(anchor, quarter, c[0], c[1], c[2]);
            if (level.isOutsideBuildHeight(p)) {
                refuse(context, "it would go outside the world at " + p.toShortString());
                return null;
            }
            if (p.equals(anchor)) continue;
            BlockState there = level.getBlockState(p);
            if (!there.canBeReplaced(context)) {
                refuse(context, there.getBlock().getName().getString() + " at " + p.toShortString() + " is in the way");
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    private void refuse(BlockPlaceContext context, String reason) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal(ReactorConstants.BREAKER_CODES[index] + " CBL Emitter does not fit: " + reason
                    + ". It builds back from the tip, so the base and barrel need clear space behind and " + (above ? "above" : "below") + " it."), true);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        int quarter = GridShapes.quarterTurns(state.getValue(FACING));
        for (int[] c : footprint().cells()) {
            BlockPos p = shapes().cellPos(pos, quarter, c[0], c[1], c[2]);
            if (p.equals(pos)) continue;
            level.setBlock(p, state.setValue(I, c[0]).setValue(J, c[1]).setValue(K, c[2]), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            int quarter = GridShapes.quarterTurns(state.getValue(FACING));
            BlockPos anchor = anchorOf(pos, state);
            for (int[] c : footprint().cells()) {
                BlockPos p = shapes().cellPos(anchor, quarter, c[0], c[1], c[2]);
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
        return shapes().of(GridShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J), state.getValue(K));
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? createTickerHelper(type, ZaryaMod.CBL_EMITTER_BE.get(), (lv, p, st, be) -> ClientLogic.get().cblEmitterTick(be))
                : null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isAnchor(state) ? new CblEmitterBE(pos, state) : null;
    }
}
