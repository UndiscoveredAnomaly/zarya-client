package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.CyclotronParts;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CyclotronRepairBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 17);

    private static final MapCodec<CyclotronRepairBlock> CODEC = simpleCodec(p -> new CyclotronRepairBlock(p, CyclotronParts.Kind.PIPE, 0, false));
    private static final VoxelShape FULL = Shapes.block();

    private final CyclotronParts.Kind kind;
    private final int index;
    private final boolean decor;

    public CyclotronRepairBlock(Properties properties, CyclotronParts.Kind kind, int index, boolean decor) {
        super(properties);
        this.kind = kind;
        this.index = index;
        this.decor = decor;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, kind.masterPart()));
    }

    public CyclotronParts.Kind kind() {
        return kind;
    }

    public int index() {
        return index;
    }

    public boolean decor() {
        return decor;
    }

    public String model() {
        return switch (kind) {
            case PIPE -> "cyclotron_pipe";
            case JUNCTION -> "cyclotron_junction_box";
            case CABLES -> decor ? "cyclotron_cables_decor" : "cyclotron_cables";
            case RF_DRIVE -> "cyclotron_rf_drive";
        };
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    public static BlockPos cellPos(BlockPos master, Direction facing, CyclotronParts.Kind kind, int part) {
        int mx = kind.masterPart();
        int dx = kind.partX(part) - mx;
        return master.relative(facing.getClockWise(), dx).above(kind.partY(part)).relative(facing.getOpposite(), kind.partZ(part));
    }

    public BlockPos masterOf(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        Direction facing = state.getValue(FACING);
        int dx = kind.partX(part) - kind.masterPart();
        return pos.relative(facing.getClockWise(), -dx).below(kind.partY(part)).relative(facing.getOpposite(), -kind.partZ(part));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (int part = 0; part < kind.cells(); part++) {
            BlockPos p = cellPos(pos, state.getValue(FACING), kind, part);
            if (level.isOutsideBuildHeight(p)) return null;
            if (!p.equals(pos) && !level.getBlockState(p).canBeReplaced(context)) return null;
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int part = 0; part < kind.cells(); part++) {
            BlockPos p = cellPos(pos, state.getValue(FACING), kind, part);
            if (!p.equals(pos)) level.setBlock(p, state.setValue(PART, part), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockPos master = masterOf(pos, state);
            for (int part = 0; part < kind.cells(); part++) {
                BlockPos p = cellPos(master, state.getValue(FACING), kind, part);
                if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, false);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return kind == CyclotronParts.Kind.RF_DRIVE ? RenderShape.MODEL : RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (kind) {
            case JUNCTION -> wall(facing);
            case CABLES -> turned(0, 0, 1, 16, 3.6, 15, facing);
            case PIPE -> {
                int x0 = 16 * kind.partX(state.getValue(PART));
                double from = Math.max(1.6, x0) - x0;
                double to = Math.min(46.4, x0 + 16) - x0;
                yield turned(from, 3.2, 4.55, to, 12.8, 15.45, facing);
            }
            default -> FULL;
        };
    }

    private static VoxelShape turned(double x0, double y0, double z0, double x1, double y1, double z1, Direction facing) {
        return switch (facing) {
            case SOUTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case EAST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case WEST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> Block.box(x0, y0, z0, x1, y1, z1);
        };
    }

    private static VoxelShape wall(Direction facing) {
        double a = 1.5, b = 14.5, c = 10, d = 16;
        return switch (facing) {
            case SOUTH -> Block.box(16 - b, a, 16 - d, 16 - a, b, 16 - c);
            case EAST -> Block.box(16 - d, a, a, 16 - c, b, b);
            case WEST -> Block.box(c, a, 16 - b, d, b, 16 - a);
            default -> Block.box(a, a, c, b, b, d);
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == kind.masterPart() ? new CyclotronRepairBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || decor) return null;
        return createTickerHelper(type, ZaryaMod.CYCLOTRON_REPAIR_BE.get(), CyclotronRepairBE::serverTick);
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
        if (decor || level.isClientSide || !(player instanceof ServerPlayer sp)) return;
        if (level.getBlockEntity(masterOf(pos, state)) instanceof CyclotronRepairBE be) be.press(sp);
    }
}
