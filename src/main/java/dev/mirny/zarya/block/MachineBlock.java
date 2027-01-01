package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.common.ServerLogic;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final Map<MachineKind, IntegerProperty> CELLS = new HashMap<>();
    private static final ThreadLocal<MachineKind> BUILDING = new ThreadLocal<>();

    private final MachineKind kind;
    private final IntegerProperty cell;
    private final Map<Integer, VoxelShape> shapes = new HashMap<>();

    public static <T extends MachineBlock> T of(MachineKind kind, Function<MachineKind, T> factory) {
        BUILDING.set(kind);
        try {
            return factory.apply(kind);
        } finally {
            BUILDING.remove();
        }
    }

    protected MachineBlock(Properties properties, MachineKind kind) {
        super(properties.noOcclusion().pushReaction(PushReaction.BLOCK));
        this.kind = kind;
        this.cell = cellProperty(kind);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(cell, kind.shape().anchor()));
    }

    private static synchronized IntegerProperty cellProperty(MachineKind kind) {
        return CELLS.computeIfAbsent(kind, k -> IntegerProperty.create("cell", 0, Math.max(1, k.shape().size() - 1)));
    }

    public MachineKind kind() {
        return kind;
    }

    public int cell(BlockState state) {
        return state.getValue(cell);
    }

    public IntegerProperty cellProperty() {
        return cell;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> of(kind, k -> new Plain(properties, k)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, cellProperty(BUILDING.get()));
    }

    public static int quarter(BlockState state) {
        return MrsaFootprint.quarterTurns(state.getValue(FACING).toYRot());
    }

    public BlockPos anchorOf(BlockPos pos, BlockState state) {
        int[] d = kind.shape().offset(state.getValue(cell), quarter(state));
        return pos.offset(-d[0], -d[1], -d[2]);
    }

    private BlockPos cellPos(BlockPos anchor, int quarter, int index) {
        int[] d = kind.shape().offset(index, quarter);
        return anchor.offset(d[0], d[1], d[2]);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        MachineShape shape = kind.shape();
        int quarter = quarter(state);
        BlockPos anchor = context.getClickedPos();
        Level level = context.getLevel();
        for (int n = 0; n < shape.size(); n++) {
            if (shape.box(n) == null) continue;
            BlockPos p = cellPos(anchor, quarter, n);
            if (level.isOutsideBuildHeight(p)) return refuse(context, "it would go outside the world at " + p.toShortString());
            if (p.equals(anchor)) continue;
            BlockState there = level.getBlockState(p);
            if (!there.canBeReplaced(context)) return refuse(context, there.getBlock().getName().getString() + " at " + p.toShortString() + " is in the way");
        }
        return state;
    }

    @Nullable
    private BlockState refuse(BlockPlaceContext context, String reason) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            MachineShape s = kind.shape();
            player.displayClientMessage(Component.literal(kind.title + " does not fit: " + reason + ". It is "
                    + s.width + " wide, " + s.height + " tall and " + s.depth + " deep."), true);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        int quarter = quarter(state);
        MachineShape shape = kind.shape();
        for (int n = 0; n < shape.size(); n++) {
            if (shape.box(n) == null || n == shape.anchor()) continue;
            level.setBlock(cellPos(pos, quarter, n), state.setValue(cell, n), 3);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(cell) != kind.shape().anchor()) {
            BlockPos anchor = anchorOf(pos, state);
            if (level.getBlockState(anchor).is(this)) level.destroyBlock(anchor, false);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            MachineShape shape = kind.shape();
            int quarter = quarter(state);
            BlockPos anchor = anchorOf(pos, state);
            if (pos.equals(anchor)) {
                for (int n = 0; n < shape.size(); n++) {
                    if (shape.box(n) == null || n == shape.anchor()) continue;
                    BlockPos p = cellPos(anchor, quarter, n);
                    BlockState there = level.getBlockState(p);
                    if (there.is(this) && there.getValue(cell) == n) level.removeBlock(p, false);
                }
                if (level.getBlockEntity(pos) instanceof StorageBE storage) net.minecraft.world.Containers.dropContents(level, pos, storage.items());
                if (!level.isClientSide) ServerLogic.get().machineRemoved(level, anchor);
            } else if (level.getBlockState(anchor).is(this)) {
                level.destroyBlock(anchor, true);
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
        int quarter = quarter(state);
        int index = state.getValue(cell);
        synchronized (shapes) {
            return shapes.computeIfAbsent(index * 4 + quarter, key -> shapeOf(index, quarter));
        }
    }

    private VoxelShape shapeOf(int index, int quarter) {
        double[] b = index < kind.shape().size() ? kind.shape().box(index) : null;
        if (b == null) return Shapes.block();
        double[] also = kind.shape().also(index);
        return also == null ? turned(b, quarter) : Shapes.or(turned(b, quarter), turned(also, quarter));
    }

    private static VoxelShape turned(double[] b, int quarter) {
        int[] a = MrsaFootprint.turn((int) b[0] - 8, (int) b[2] - 8, quarter);
        int[] c = MrsaFootprint.turn((int) b[3] - 8, (int) b[5] - 8, quarter);
        return Block.box(Math.min(a[0], c[0]) + 8, b[1], Math.min(a[1], c[1]) + 8, Math.max(a[0], c[0]) + 8, b[4], Math.max(a[1], c[1]) + 8);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(cell) == kind.shape().anchor() ? MachineBE.create(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (state.getValue(cell) != kind.shape().anchor()) return null;
        return (l, p, s, be) -> {
            if (be instanceof MachineBE machine) MachineBE.tick(l, p, s, machine);
        };
    }

    public static final class Plain extends MachineBlock {
        public Plain(Properties properties, MachineKind kind) {
            super(properties, kind);
        }
    }

    private InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        BlockPos anchor = anchorOf(pos, state);
        if (!(level.getBlockEntity(anchor) instanceof MachineBE machine)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return ServerLogic.get().machineUse(machine, player, hand);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!handles(stack)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        InteractionResult result = use(state, level, pos, player, hand);
        return result.consumesAction() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    protected boolean handles(ItemStack stack) {
        if (kind == MachineKind.SELF_DESTRUCT && stack.getItem() instanceof dev.mirny.zarya.item.NukeDiskItem) return true;
        if (kind.medical()) return !(stack.getItem() instanceof dev.mirny.zarya.item.DebugScrewdriverItem);
        return stack.getItem() instanceof dev.mirny.zarya.item.ToolItem || stack.getItem() instanceof dev.mirny.zarya.item.RepairPartItem
                || stack.is(dev.mirny.zarya.ZaryaMod.SPENT_TRANSFORMER_PART.get());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return use(state, level, pos, player, InteractionHand.MAIN_HAND);
    }
}
