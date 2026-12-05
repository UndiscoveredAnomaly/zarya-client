package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AlertBeaconBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final double HEIGHT = BeaconBounds.HEIGHT;
    public static final double OUTSET = -0.5;

    private static final MapCodec<AlertBeaconBlock> CODEC = simpleCodec(AlertBeaconBlock::new);

    private final double outset;
    private final VoxelShape[] shapes = new VoxelShape[6];

    public AlertBeaconBlock(Properties properties) {
        this(properties, 0);
    }

    protected AlertBeaconBlock(Properties properties, double outset) {
        super(properties);
        this.outset = outset;
        for (Direction facing : Direction.values()) {
            double[] b = BeaconBounds.of(facing.getAxis().ordinal(), facing.getAxisDirection() == Direction.AxisDirection.POSITIVE, outset * 16);
            shapes[facing.get3DDataValue()] = Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        }
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    public double outset() {
        return outset;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AlertBeaconBE(pos, state);
    }
}
