package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.IdSlotContainer;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.chat.IntercomInsert;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KeycardAuthBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final MapCodec<KeycardAuthBlock> CODEC = simpleCodec(KeycardAuthBlock::new);
    private static final VoxelShape NORTH = Block.box(2.75, 4.25, 14.25, 13.25, 11.75, 16);
    private static final VoxelShape SOUTH = Block.box(2.75, 4.25, 0, 13.25, 11.75, 1.75);
    private static final VoxelShape EAST = Block.box(0, 4.25, 2.75, 1.75, 11.75, 13.25);
    private static final VoxelShape WEST = Block.box(14.25, 4.25, 2.75, 16, 11.75, 13.25);

    public KeycardAuthBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KeycardAuthBE(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ZaryaMod.KEYCARD_AUTH_BE.get(), KeycardAuthBE::tick);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public enum Zone { SLOT, DELTA, GAMMA, EPSILON, OTHER }

    public static Zone zoneAt(double mx, double my) {
        if (mx >= 4.0 && mx <= 7.0 && my >= 5.25 && my <= 10.75) return Zone.SLOT;
        if (mx >= 8.35 && mx <= 12.1) {
            if (my >= 8.9 && my <= 10.1) return Zone.DELTA;
            if (my >= 7.45 && my <= 8.55) return Zone.GAMMA;
            if (my >= 6.0 && my <= 7.1) return Zone.EPSILON;
        }
        return Zone.OTHER;
    }

    static AlertCode codeOf(Zone zone) {
        return switch (zone) {
            case DELTA -> AlertCode.DELTA;
            case GAMMA -> AlertCode.GAMMA;
            case EPSILON -> AlertCode.EPSILON;
            default -> null;
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.CONSUME;
        return use(level, pos, state, player, hit) ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return use(level, pos, state, player, hit) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    private static boolean use(Level level, BlockPos pos, BlockState state, Player player, BlockHitResult hit) {
        Direction facing = state.getValue(FACING);
        if (hit.getDirection() != facing) return false;
        if (!(level.getBlockEntity(pos) instanceof KeycardAuthBE be)) return false;
        if (!level.isClientSide) ServerLogic.get().shiftRefresh(level, be);
        Vec3 at = hit.getLocation();
        double[] m = QpuFaceplate.toModel(pos.getX(), pos.getY(), pos.getZ(), facing.toYRot(), at.x, at.y, at.z);
        Zone zone = zoneAt(m[0], m[1]);
        if (!be.card().isEmpty()) {
            if (!level.isClientSide) {
                if (zone == Zone.SLOT) {
                    ItemStack card = be.card();
                    be.setCard(ItemStack.EMPTY);
                    if (IdSlotContainer.card(player).isEmpty()) IdSlotContainer.setCard(player, card);
                    else if (!player.getInventory().add(card)) player.drop(card, false);
                    click(level, pos);
                    ServerLogic.get().keycardAuthCardRemoved(level, pos);
                } else {
                    AlertCode code = codeOf(zone);
                    if (code != null) ServerLogic.get().keycardAuthPress(be, level, pos, player, code);
                }
            }
            return true;
        }
        if (zone != Zone.SLOT) {
            if (!level.isClientSide && codeOf(zone) != null) denied(level, pos);
            return zone != Zone.OTHER;
        }
        ItemStack held = player.getMainHandItem();
        boolean inHand = held.getItem() instanceof IdCardItem;
        ItemStack slotCard = IdSlotContainer.card(player);
        IntercomInsert.Source source = IntercomInsert.pick(inHand, slotCard.getItem() instanceof IdCardItem);
        if (source == IntercomInsert.Source.NONE) return false;
        if (!level.isClientSide) {
            ItemStack inserting = source == IntercomInsert.Source.HAND ? held : slotCard;
            if (!IdCardItem.data(inserting).accessFlags().contains(AccessFlag.ADMIN)) {
                denied(level, pos);
                if (player instanceof ServerPlayer sp) sp.displayClientMessage(Component.literal("ADMIN ACCESS REQUIRED"), true);
                return true;
            }
            if (source == IntercomInsert.Source.HAND) {
                be.setCard(held.split(1), player.getUUID());
            } else {
                be.setCard(slotCard.copy(), player.getUUID());
                IdSlotContainer.setCard(player, ItemStack.EMPTY);
            }
            click(level, pos);
        }
        return true;
    }

    private static void click(Level level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.READER_CLICK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void denied(Level level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.READER_DENIED.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof KeycardAuthBE be && !be.card().isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, be.card());
            }
            ServerLogic.get().keycardAuthRemoved(level, pos);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
