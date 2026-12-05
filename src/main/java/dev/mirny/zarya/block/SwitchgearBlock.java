package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Grid;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SwitchgearBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final int WIDTH = 2;
    public static final int HEIGHT = 3;
    public static final IntegerProperty I = IntegerProperty.create("i", 0, WIDTH - 1);
    public static final IntegerProperty J = IntegerProperty.create("j", 0, HEIGHT - 1);

    public static final GridShapes SHAPES = new GridShapes(new GridFootprint("/data/zarya/switchgear/boxes.txt", WIDTH, HEIGHT, 1, 0, 0, 0, false));

    private static final MapCodec<SwitchgearBlock> CODEC = simpleCodec(properties -> new SwitchgearBlock(properties, SwitchgearKind.PRIMARY));

    private final SwitchgearKind kind;

    public SwitchgearBlock(Properties properties, SwitchgearKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(I, 0).setValue(J, 0));
    }

    public SwitchgearKind kind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, I, J);
    }

    private static boolean isAnchor(BlockState state) {
        return state.getValue(I) == 0 && state.getValue(J) == 0;
    }

    private static BlockPos anchorOf(BlockPos pos, BlockState state) {
        return SHAPES.anchorOf(pos, GridShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J), 0);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        int quarter = GridShapes.quarterTurns(facing);
        BlockPos anchor = context.getClickedPos();
        Level level = context.getLevel();
        for (int[] c : SHAPES.footprint().cells()) {
            BlockPos p = SHAPES.cellPos(anchor, quarter, c[0], c[1], c[2]);
            if (level.isOutsideBuildHeight(p)) return refuse(context, "it would go outside the world at " + p.toShortString());
            if (p.equals(anchor)) continue;
            BlockState there = level.getBlockState(p);
            if (!there.canBeReplaced(context)) return refuse(context, there.getBlock().getName().getString() + " at " + p.toShortString() + " is in the way");
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    private BlockState refuse(BlockPlaceContext context, String reason) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal(kind.title() + " does not fit: " + reason
                    + ". It is 2 blocks wide and 3 tall, and builds from the bottom corner on the viewer's right."), true);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        int quarter = GridShapes.quarterTurns(state.getValue(FACING));
        for (int[] c : SHAPES.footprint().cells()) {
            BlockPos p = SHAPES.cellPos(pos, quarter, c[0], c[1], c[2]);
            if (p.equals(pos)) continue;
            level.setBlock(p, state.setValue(I, c[0]).setValue(J, c[1]), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            int quarter = GridShapes.quarterTurns(state.getValue(FACING));
            BlockPos anchor = anchorOf(pos, state);
            for (int[] c : SHAPES.footprint().cells()) {
                BlockPos p = SHAPES.cellPos(anchor, quarter, c[0], c[1], c[2]);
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
        return SHAPES.of(GridShapes.quarterTurns(state.getValue(FACING)), state.getValue(I), state.getValue(J), 0);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isAnchor(state) ? new SwitchgearBE(pos, state) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos anchor = anchorOf(pos, state);
        Vec3 at = hit.getLocation();
        double[] model = SwitchgearGeometry.toModel(at.x - (anchor.getX() + 0.5), at.y - (anchor.getY() + 0.5), at.z - (anchor.getZ() + 0.5),
                state.getValue(FACING).toYRot());
        if (!SwitchgearGeometry.overLever(model[0], model[1], model[2])) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        return ServerLogic.get().switchgearUse(this, level, anchor, player);
    }
}
