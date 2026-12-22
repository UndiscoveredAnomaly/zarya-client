package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.common.ShiftStamped;
import dev.mirny.zarya.comms.CommsConsoleKind;
import dev.mirny.zarya.comms.CommsScreenState;
import dev.mirny.zarya.item.IdCardItem;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CommsConsoleBE extends BlockEntity implements ShiftStamped {
    private static final long NEVER = Long.MIN_VALUE / 4;

    private ItemStack card = ItemStack.EMPTY;
    private UUID inserter;
    private int shiftStamp;
    private long insertedAt = NEVER;
    private long removedAt = NEVER;
    private ItemStack slideOut = ItemStack.EMPTY;
    private long slideStart = Long.MIN_VALUE / 2;
    private ItemStack card2 = ItemStack.EMPTY;
    private ItemStack slideOut2 = ItemStack.EMPTY;
    private long slideStart2 = Long.MIN_VALUE / 2;

    public CommsConsoleBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.COMMS_CONSOLE_BE.get(), pos, state);
    }

    public CommsConsoleKind kind() {
        return getBlockState().getBlock() instanceof CommsConsoleBlock block ? block.kind() : CommsConsoleKind.BRIDGE;
    }

    public ItemStack card() {
        return card;
    }

    public UUID inserter() {
        return inserter;
    }

    public ItemStack card2() {
        return card2;
    }

    public ItemStack card(int slot) {
        return slot == 0 ? card : card2;
    }

    public boolean authorised() {
        AccessFlag required = kind().requiredFlag();
        return !card.isEmpty() && card.getItem() instanceof IdCardItem
                && (required == null || IdCardItem.data(card).accessFlags().contains(required));
    }

    public CommsScreenState screen(long now) {
        if (kind() == CommsConsoleKind.TRIM) return CommsScreenState.ONLINE;
        return CommsScreenState.of(!card.isEmpty(), authorised(), now - insertedAt, now - removedAt);
    }

    public void insert2(ItemStack stack) {
        card2 = stack;
        changed();
    }

    public ItemStack take2() {
        ItemStack out = card2;
        card2 = ItemStack.EMPTY;
        changed();
        return out;
    }

    public void replace(int slot, ItemStack stack) {
        if (slot == 0) card = stack;
        else card2 = stack;
        changed();
    }

    public long sinceInsert(long now) {
        return now - insertedAt;
    }

    public long sinceRemoved(long now) {
        return now - removedAt;
    }

    public void insert(ItemStack stack, UUID by, long now) {
        card = stack;
        inserter = by;
        insertedAt = now;
        changed();
    }

    public ItemStack take(long now) {
        ItemStack out = card;
        card = ItemStack.EMPTY;
        inserter = null;
        removedAt = now;
        changed();
        return out;
    }

    public void clearCard() {
        card = ItemStack.EMPTY;
        card2 = ItemStack.EMPTY;
        inserter = null;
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
        if (level == null) return false;
        if (!card.isEmpty()) take(level.getGameTime());
        if (!card2.isEmpty()) take2();
        return true;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        if (!card2.isEmpty()) tag.put("card2", card2.save(registries));
        tag.putLong("insertedAt", insertedAt);
        tag.putLong("removedAt", removedAt);
        return tag;
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        ItemStack before = card;
        ItemStack before2 = card2;
        card = ItemStack.EMPTY;
        card2 = ItemStack.EMPTY;
        super.onDataPacket(net, pkt, registries);
        if (level == null) return;
        if (before2.isEmpty() && !card2.isEmpty()) {
            slideOut2 = ItemStack.EMPTY;
            slideStart2 = level.getGameTime();
        } else if (!before2.isEmpty() && card2.isEmpty()) {
            slideOut2 = before2;
            slideStart2 = level.getGameTime();
        }
        if (before.isEmpty() && !card.isEmpty()) {
            slideOut = ItemStack.EMPTY;
            slideStart = level.getGameTime();
        } else if (!before.isEmpty() && card.isEmpty()) {
            slideOut = before;
            slideStart = level.getGameTime();
        }
    }

    public ItemStack slideOut2() {
        return slideOut2;
    }

    public long slideStart2() {
        return slideStart2;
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

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        if (!card2.isEmpty()) tag.put("card2", card2.save(registries));
        if (inserter != null) tag.putUUID("inserter", inserter);
        tag.putInt(KEY, shiftStamp);
        tag.putLong("insertedAt", insertedAt);
        tag.putLong("removedAt", removedAt);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        card = tag.contains("card") ? ItemStack.parseOptional(registries, tag.getCompound("card")) : ItemStack.EMPTY;
        card2 = tag.contains("card2") ? ItemStack.parseOptional(registries, tag.getCompound("card2")) : ItemStack.EMPTY;
        inserter = tag.hasUUID("inserter") ? tag.getUUID("inserter") : null;
        shiftStamp = tag.getInt(KEY);
        insertedAt = tag.contains("insertedAt") ? tag.getLong("insertedAt") : NEVER;
        removedAt = tag.contains("removedAt") ? tag.getLong("removedAt") : NEVER;
    }
}
