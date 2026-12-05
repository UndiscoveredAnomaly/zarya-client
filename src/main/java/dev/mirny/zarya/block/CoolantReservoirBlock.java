package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoolantReservoirBlock extends BaseEntityBlock {
    public static final int HEIGHT = 8;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, HEIGHT - 1);

    private static final MapCodec<CoolantReservoirBlock> CODEC = simpleCodec(CoolantReservoirBlock::new);

    public CoolantReservoirBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos base = context.getClickedPos();
        Level level = context.getLevel();
        for (int i = 0; i < HEIGHT; i++) {
            BlockPos pos = base.above(i);
            if (level.isOutsideBuildHeight(pos)) return null;
            if (i > 0 && !level.getBlockState(pos).canBeReplaced(context)) return null;
        }
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int i = 1; i < HEIGHT; i++) {
            level.setBlock(pos.above(i), state.setValue(PART, i), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockPos base = pos.below(state.getValue(PART));
            for (int i = 0; i < HEIGHT; i++) {
                BlockPos part = base.above(i);
                if (!part.equals(pos) && level.getBlockState(part).is(this)) level.destroyBlock(part, true);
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
        return shapes[state.getValue(PART)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (state.getValue(PART) >= fillHeight(level)) return;

        if (!(entity instanceof LivingEntity) || entity.getInBlockState().is(this)) {
            entity.makeStuckInBlock(state, new Vec3(0.9, 1.5, 0.9));
        }
        entity.setIsInPowderSnow(true);
    }

    private static double fillHeight(Level level) {
        double percent;
        if (level.isClientSide) {
            percent = ClientState.get().reservoir();
        } else {
            MinecraftServer server = level.getServer();
            percent = server == null ? 0 : ServerLogic.get().reservoirPercent(server);
        }
        return HEIGHT * Mth.clamp(percent / 100.0, 0.0, 1.0);
    }

    private static final VoxelShape[] shapes = buildShapes();

    private static VoxelShape[] buildShapes() {
        VoxelShape[] out = new VoxelShape[HEIGHT];
        for (int i = 0; i < HEIGHT; i++) {
            out[i] = Block.box(0, 0, 0, 16, 16, 16);
        }
        return out;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == 0 ? new CoolantReservoirBE(pos, state) : null;
    }
}
