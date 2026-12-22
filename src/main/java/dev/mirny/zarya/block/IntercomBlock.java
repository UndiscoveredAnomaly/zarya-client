package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.access.IdSlotContainer;
import dev.mirny.zarya.common.chat.IntercomInsert;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IntercomBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final MapCodec<IntercomBlock> CODEC = simpleCodec(IntercomBlock::new);
    private static final VoxelShape NORTH = Block.box(1.5, 4.25, 14.25, 14.5, 11.75, 16);
    private static final VoxelShape SOUTH = Block.box(1.5, 4.25, 0, 14.5, 11.75, 1.75);
    private static final VoxelShape EAST = Block.box(0, 4.25, 1.5, 1.75, 11.75, 14.5);
    private static final VoxelShape WEST = Block.box(14.25, 4.25, 1.5, 16, 11.75, 14.5);

    public IntercomBlock(Properties properties) {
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
        return new IntercomBE(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ZaryaMod.INTERCOM_BE.get(), IntercomBE::tick);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.CONSUME;
        return use(level, pos, player) ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return use(level, pos, player) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    private static boolean use(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof IntercomBE be)) return false;
        if (!level.isClientSide) ServerLogic.get().shiftRefresh(level, be);
        if (!be.card().isEmpty()) {
            if (!level.isClientSide) {
                ItemStack card = be.card();
                be.setCard(ItemStack.EMPTY);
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
        if (!level.isClientSide) {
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

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof IntercomBE be && !be.card().isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, be.card());
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
