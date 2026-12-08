package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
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

public class FuelLineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);
    public static final int MIDDLE = 1;
    public static final String MODEL = "cbl_fuel_line";

    private static final MapCodec<FuelLineBlock> CODEC = simpleCodec(properties -> new FuelLineBlock(properties, 0, 'A'));
    private static final VoxelShape SHAPE = Block.box(0, 2, 0, 16, 16, 16);

    private final int cbl;
    private final char letter;

    public FuelLineBlock(Properties properties, int cbl, char letter) {
        super(properties);
        this.cbl = cbl;
        this.letter = letter;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, MIDDLE));
    }

    public int port() {
        return 2 * cbl + (letter - 'A');
    }

    public int cbl() {
        return cbl;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    private BlockPos partPos(BlockPos pos, BlockState state, int part) {
        return pos.relative(state.getValue(FACING).getClockWise(), part - state.getValue(PART));
    }

    public BlockPos middleOf(BlockPos pos, BlockState state) {
        return partPos(pos, state, MIDDLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (int part = 0; part < 3; part++) {
            BlockPos p = partPos(pos, state, part);
            if (level.isOutsideBuildHeight(p)) return null;
            if (!p.equals(pos) && !level.getBlockState(p).canBeReplaced(context)) return null;
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int part = 0; part < 3; part++) {
            BlockPos p = partPos(pos, state, part);
            if (!p.equals(pos)) level.setBlock(p, state.setValue(PART, part), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            for (int part = 0; part < 3; part++) {
                BlockPos p = partPos(pos, state, part);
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
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == MIDDLE ? new FuelLineBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return createTickerHelper(type, ZaryaMod.FUEL_LINE_BE.get(), (lv, p, st, be) -> ClientLogic.get().fuelLineTick(lv, p, st, be));
        }
        return createTickerHelper(type, ZaryaMod.FUEL_LINE_BE.get(), FuelLineBE::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || player.isSecondaryUseActive()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        interact(state, level, pos, player);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        interact(state, level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void interact(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return;
        if (level.getBlockEntity(middleOf(pos, state)) instanceof FuelLineBE be) be.press(sp);
    }
}
