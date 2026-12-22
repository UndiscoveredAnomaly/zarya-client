package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import dev.mirny.zarya.common.chat.IntercomWarning;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class IntercomBE extends BlockEntity implements ShiftStamped {
    private ItemStack card = ItemStack.EMPTY;
    private UUID inserter;
    private boolean warned;
    private int shiftStamp;
    private ItemStack slideOut = ItemStack.EMPTY;
    private long slideStart = Long.MIN_VALUE / 2;

    public IntercomBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.INTERCOM_BE.get(), pos, state);
    }

    public ItemStack card() {
        return card;
    }

    public void setCard(ItemStack stack, UUID by) {
        card = stack;
        inserter = stack.isEmpty() ? null : by;
        warned = false;
        changed();
    }

    public void setCard(ItemStack stack) {
        card = stack;
        inserter = null;
        warned = false;
        changed();
    }

    @Override
    public int shiftStamp() {
        return shiftStamp;
    }

    @Override
    public void setShiftStamp(int shift) {
        shiftStamp = shift;
        setChanged();
    }

    @Override
    public boolean expire() {
        if (!card.isEmpty()) setCard(ItemStack.EMPTY);
        return true;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("filled", !card.isEmpty());
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        return tag;
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        ItemStack before = card;
        super.onDataPacket(net, pkt, registries);
        if (level == null) return;
        if (before.isEmpty() && !card.isEmpty()) {
            slideOut = ItemStack.EMPTY;
            slideStart = level.getGameTime();
        } else if (!before.isEmpty() && card.isEmpty()) {
            slideOut = before;
            slideStart = level.getGameTime();
        }
    }

    public ItemStack slideOut() {
        return slideOut;
    }

    public long slideStart() {
        return slideStart;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, IntercomBE be) {
        if (level.isClientSide) return;
        ServerLogic.get().shiftRefresh(level, be);
        if (be.card.isEmpty() || be.inserter == null || level.getGameTime() % IntercomWarning.CHECK_TICKS != 0) return;
        if (!(level.getPlayerByUUID(be.inserter) instanceof ServerPlayer player)) return;
        double dist = player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (IntercomWarning.shouldWarn(dist, be.warned)) {
            be.warned = true;
            player.displayClientMessage(Component.literal("Your ID card is still in the intercom."), true);
        } else if (!IntercomWarning.away(dist)) {
            be.warned = false;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        if (inserter != null) tag.putUUID("inserter", inserter);
        tag.putInt(KEY, shiftStamp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        card = tag.contains("card") ? ItemStack.parseOptional(registries, tag.getCompound("card")) : ItemStack.EMPTY;
        inserter = tag.hasUUID("inserter") ? tag.getUUID("inserter") : null;
        shiftStamp = tag.getInt(KEY);
    }
}
