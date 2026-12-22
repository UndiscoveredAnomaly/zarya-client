package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.access.IdCardRules;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.access.IdSlotContainer;
import dev.mirny.zarya.comms.CommsConsoleKind;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.chat.IntercomInsert;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CommsConsoleBlock extends BaseEntityBlock {
    public static final int WIDTH = 2;
    public static final int HEIGHT = 2;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, WIDTH - 1);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, HEIGHT - 1);

    public static final double SLOT_X0 = 1.0;
    public static final double SLOT_X1 = 8.2;
    public static final double SLOT2_X0 = 8.4;
    public static final double SLOT2_X1 = 14.8;
    public static final double SLOT_Y0 = 13.3;
    public static final double SLOT_Y1 = 15.7;

    private static final MapCodec<CommsConsoleBlock> CODEC =
            simpleCodec(properties -> new CommsConsoleBlock(properties, CommsConsoleKind.BRIDGE));

    private final CommsConsoleKind kind;

    public CommsConsoleBlock(Properties properties, CommsConsoleKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COL, 0).setValue(ROW, 0));
    }

    public CommsConsoleKind kind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, COL, ROW);
    }

    public static Direction rightOf(Direction facing) {
        return facing.getOpposite().getClockWise();
    }

    private static BlockPos cell(BlockPos origin, Direction facing, int col, int row) {
        return origin.relative(rightOf(facing), col).above(row);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos origin = context.getClickedPos();
        Level level = context.getLevel();
        for (int col = 0; col < WIDTH; col++) {
            for (int row = 0; row < HEIGHT; row++) {
                if (col == 0 && row == 0) continue;
                BlockPos p = cell(origin, facing, col, row);
                if (level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced(context)) return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing).setValue(COL, 0).setValue(ROW, 0);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = state.getValue(FACING);
        for (int col = 0; col < WIDTH; col++) {
            for (int row = 0; row < HEIGHT; row++) {
                if (col == 0 && row == 0) continue;
                level.setBlock(cell(pos, facing, col, row), state.setValue(COL, col).setValue(ROW, row), 3);
            }
        }
    }

    public static BlockPos originOf(BlockState state, BlockPos pos) {
        return pos.relative(rightOf(state.getValue(FACING)), -state.getValue(COL)).below(state.getValue(ROW));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            BlockPos origin = originOf(state, pos);
            if (!level.isClientSide && level.getBlockEntity(origin) instanceof CommsConsoleBE be) {
                if (!be.card().isEmpty()) {
                    Containers.dropItemStack(level, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, be.card());
                }
                if (!be.card2().isEmpty()) {
                    Containers.dropItemStack(level, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, be.card2());
                }
                be.clearCard();
            }
            for (int col = 0; col < WIDTH; col++) {
                for (int row = 0; row < HEIGHT; row++) {
                    BlockPos p = cell(origin, facing, col, row);
                    if (!p.equals(pos) && level.getBlockState(p).is(this)) level.destroyBlock(p, true);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    private static VoxelShape rotated(Direction facing, double x0, double y0, double z0, double x1, double y1, double z1) {
        return switch (facing) {
            case SOUTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case EAST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case WEST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> Block.box(x0, y0, z0, x1, y1, z1);
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (state.getValue(ROW) == 0) {
            return Shapes.or(rotated(facing, 0, 0, 5, 16, 16, 16), rotated(facing, 0, 13, 0, 16, 16, 5));
        }
        return rotated(facing, 0, 0, 4, 16, 15, 14);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(COL) == 0 && state.getValue(ROW) == 0 ? new CommsConsoleBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ZaryaMod.COMMS_CONSOLE_BE.get(),
                (l, p, s, be) -> ServerLogic.get().shiftRefresh(l, be));
    }

    public static double[] modelPoint(BlockState state, BlockPos pos, Vec3 hit) {
        Direction facing = state.getValue(FACING);
        double lx = (hit.x - pos.getX()) * 16;
        double ly = (hit.y - pos.getY()) * 16;
        double lz = (hit.z - pos.getZ()) * 16;
        double depth = switch (facing) {
            case SOUTH -> 16 - lz;
            case EAST -> 16 - lx;
            case WEST -> lx;
            default -> lz;
        };
        Direction left = facing.getClockWise();
        double axis = left.getAxis() == Direction.Axis.X ? lx : lz;
        double along = left.getAxisDirection() == Direction.AxisDirection.POSITIVE ? axis : 16 - axis;
        return new double[]{along + 16.0 * (1 - state.getValue(COL)), ly + 16.0 * state.getValue(ROW), depth};
    }

    private boolean slotAt(BlockState state, BlockPos pos, BlockHitResult hit) {
        return slotIndex(state, pos, hit) >= 0;
    }

    private int slotIndex(BlockState state, BlockPos pos, BlockHitResult hit) {
        if (hit.getDirection() != state.getValue(FACING)) return -1;
        double[] m = modelPoint(state, pos, hit.getLocation());
        if (m[1] < SLOT_Y0 || m[1] > SLOT_Y1) return -1;
        if (m[0] >= SLOT_X0 && m[0] <= SLOT_X1) return 0;
        if (kind.twoSlots() && m[0] >= SLOT2_X0 && m[0] <= SLOT2_X1) return 1;
        return -1;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        int index = slotIndex(state, pos, hit);
        if (index < 0) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.CONSUME;
        return slot(state, level, pos, player, index) ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int index = slotIndex(state, pos, hit);
        if (index >= 0) {
            return slot(state, level, pos, player, index) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(originOf(state, pos)) instanceof CommsConsoleBE be)) return InteractionResult.PASS;
        if (level.isClientSide) ClientLogic.get().commsClick(be);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean slot(BlockState state, Level level, BlockPos pos, Player player, int index) {
        if (!(level.getBlockEntity(originOf(state, pos)) instanceof CommsConsoleBE be)) return false;
        if (!level.isClientSide) ServerLogic.get().shiftRefresh(level, be);
        if (!be.card(index).isEmpty()) {
            if (!level.isClientSide) {
                ItemStack card = index == 0 ? be.take(level.getGameTime()) : be.take2();
                if (IdSlotContainer.card(player).isEmpty()) IdSlotContainer.setCard(player, card);
                else if (!player.getInventory().add(card)) player.drop(card, false);
                click(level, pos);
            }
            return true;
        }
        ItemStack held = player.getMainHandItem();
        boolean inHand = held.getItem() instanceof IdCardItem;
        ItemStack slotCard = IdSlotContainer.card(player);
        IntercomInsert.Source source = IntercomInsert.pick(inHand, slotCard.getItem() instanceof IdCardItem);
        if (source == IntercomInsert.Source.NONE) return false;
        ItemStack offered = source == IntercomInsert.Source.HAND ? held : slotCard;
        if (refuses(be.kind(), index, offered)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("The " + be.kind().display() + " will not accept this card."), true);
                level.playSound(null, pos, ModSounds.READER_DENIED.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }
        if (!level.isClientSide) {
            ItemStack put = source == IntercomInsert.Source.HAND ? held.split(1) : slotCard.copy();
            if (source != IntercomInsert.Source.HAND) IdSlotContainer.setCard(player, ItemStack.EMPTY);
            if (index == 0) be.insert(put, player.getUUID(), level.getGameTime());
            else be.insert2(put);
            click(level, pos);
        }
        return true;
    }

    private static boolean refuses(CommsConsoleKind kind, int index, ItemStack stack) {
        boolean editSlot = kind == CommsConsoleKind.TRIM || (kind == CommsConsoleKind.IDENTIFICATION && index == 1);
        return editSlot && IdCardRules.consoleRefuses(IdCardItem.tier(stack));
    }

    private static void click(Level level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.READER_CLICK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
