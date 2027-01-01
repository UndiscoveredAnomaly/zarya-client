package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.panel.Deck;
import dev.mirny.zarya.panel.PanelDef;
import dev.mirny.zarya.panel.PanelDefs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ConsoleBlock extends BaseEntityBlock {
    public static final int MAX_WIDTH = 8;

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, MAX_WIDTH - 1);
    public static final int MAX_HEIGHT = 3;
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, MAX_HEIGHT - 1);
    public static final EnumProperty<ConsolePos> POS = EnumProperty.create("pos", ConsolePos.class);

    private static final MapCodec<ConsoleBlock> CODEC =
            simpleCodec(properties -> new ConsoleBlock(properties, PanelDefs.ALL.get(0)));

    private final PanelDef def;

    public ConsoleBlock(Properties properties, PanelDef def) {
        super(properties);
        this.def = def;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COL, 0).setValue(ROW, 0)
                .setValue(POS, ConsolePos.SINGLE));
    }

    public PanelDef def() {
        return def;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, COL, ROW, POS);
    }

    public static Direction rightOf(Direction facing) {
        return facing.getOpposite().getClockWise();
    }

    private static BlockPos cell(BlockPos origin, Direction facing, int col) {
        return origin.relative(rightOf(facing), col);
    }

    private static BlockPos cell(BlockPos origin, Direction facing, int col, int row) {
        return cell(origin, facing, col).above(row);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos origin = context.getClickedPos();
        Level level = context.getLevel();
        for (int col = 0; col < def.width(); col++) {
            for (int row = 0; row < def.height(); row++) {
                if (col == 0 && row == 0) continue;
                BlockPos p = cell(origin, facing, col, row);
                if (level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced(context)) return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing).setValue(COL, 0).setValue(ROW, 0)
                .setValue(POS, ConsolePos.of(0, def.width()));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = state.getValue(FACING);
        for (int col = 0; col < def.width(); col++) {
            for (int row = 0; row < def.height(); row++) {
                if (col == 0 && row == 0) continue;
                level.setBlock(cell(pos, facing, col, row), state.setValue(COL, col).setValue(ROW, row)
                        .setValue(POS, ConsolePos.of(col, def.width())), 3);
            }
        }
    }

    static void fillUp(Level level, BlockPos origin) {
        if (!level.isLoaded(origin)) return;
        BlockState state = level.getBlockState(origin);
        if (!(state.getBlock() instanceof ConsoleBlock block)) return;
        Direction facing = state.getValue(FACING);
        for (int col = 0; col < block.def.width(); col++) {
            for (int row = 1; row < block.def.height(); row++) {
                BlockPos p = cell(origin, facing, col, row);
                if (!level.isLoaded(p) || level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced()) continue;
                level.setBlock(p, state.setValue(COL, col).setValue(ROW, row).setValue(POS, ConsolePos.of(col, block.def.width())), 3);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            BlockPos origin = pos.relative(rightOf(facing), -state.getValue(COL)).below(state.getValue(ROW));
            for (int col = 0; col < def.width(); col++) {
                for (int row = 0; row < def.height(); row++) {
                    BlockPos p = cell(origin, facing, col, row);
                    if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, true);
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
        return ConsoleShapes.of(def, state.getValue(FACING), state.getValue(ROW));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(COL) == 0 && state.getValue(ROW) == 0 ? new ConsoleBE(pos, state) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        Direction facing = state.getValue(FACING);
        int col = state.getValue(COL);
        int row = state.getValue(ROW);

        double[] eye = panelPoint(facing, col, row, pos, player.getEyePosition());
        double[] target = panelPoint(facing, col, row, pos, hit.getLocation());
        if (def.station() != null) {
            dev.mirny.zarya.panel.Station.Touch touch = touch(state, pos, player.getEyePosition(), hit.getLocation());
            if (touch == null) return InteractionResult.PASS;
            if (level.isClientSide || touch.spot() < 0) return InteractionResult.SUCCESS;
            BlockPos at = pos.relative(rightOf(facing), -col).below(row);
            if (!(level.getBlockEntity(at) instanceof ConsoleBE console)) return InteractionResult.PASS;
            return ServerLogic.get().stationClick(this, touch, console, level, pos, player);
        }
        double[] spot = PanelSpace.deckPoint(eye, target, def.deckY(), def.width() * 16.0);
        if (spot == null || hit.getDirection() == Direction.DOWN || target[1] < def.deckY() - 0.5 || target[2] > def.towerZ() - 0.01) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos origin = pos.relative(rightOf(facing), -col).below(row);
        if (!(level.getBlockEntity(origin) instanceof ConsoleBE console)) return InteractionResult.PASS;

        float a = (float) spot[0];
        float b = (float) spot[1];
        int index = def.hit(a, b);
        if (index < 0) return InteractionResult.SUCCESS;

        return ServerLogic.get().consoleClick(this, index, console, b, level, pos, player);
    }

    public dev.mirny.zarya.panel.Station.Touch touch(BlockState state, BlockPos pos, Vec3 eye, Vec3 at) {
        if (def.station() == null) return null;
        Direction facing = state.getValue(FACING);
        int col = state.getValue(COL);
        int row = state.getValue(ROW);
        return def.station().touch(panelPoint(facing, col, row, pos, eye), panelPoint(facing, col, row, pos, at));
    }

    public String pointed(BlockState state, BlockPos pos, Vec3 eye, Vec3 at) {
        if (def.station() == null) return null;
        Direction facing = state.getValue(FACING);
        int col = state.getValue(COL);
        int row = state.getValue(ROW);
        return def.station().pointed(panelPoint(facing, col, row, pos, eye), panelPoint(facing, col, row, pos, at));
    }

    private double[] panelPoint(Direction facing, int col, int row, BlockPos pos, Vec3 world) {
        return PanelSpace.toPanel((facing.get2DDataValue() + 2) & 3, col, def.width(), (world.x - pos.getX()) * 16,
                (world.y - pos.getY()) * 16 + 16 * row, (world.z - pos.getZ()) * 16);
    }
}
