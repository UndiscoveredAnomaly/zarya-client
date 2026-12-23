package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.common.LockerSlots;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LockerBE extends RandomizableContainerBlockEntity implements ShiftStamped {
    public static final int READ_TICKS = KeycardReaderBE.READ_TICKS;
    public static final int SLIDE_TICKS = KeycardReaderBE.SLIDE_TICKS;

    public enum Pending { NONE, UNLOCK, LOCK, HACK }

    public final Set<AccessFlag> required = EnumSet.noneOf(AccessFlag.class);
    public boolean requireAll;
    public float anim;
    public double animTime = -1;
    public long cardStart = Long.MIN_VALUE / 2;
    public String cardTrim = "";

    private NonNullList<ItemStack> items;
    private NonNullList<ItemStack> stock;
    private boolean synced;
    private int stockShift = UNSTAMPED;
    private Pending pending = Pending.NONE;
    private boolean pendingGranted;
    private long pendingDue;

    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            setOpen(state, true);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.6F, 0.9F);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            setOpen(state, false);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 0.9F);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int old, int now) {
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == LockerBE.this;
        }
    };

    public LockerBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.LOCKER_BE.get(), pos, state);
        items = NonNullList.withSize(LockerSlots.normalize(ServerLogic.get().lockerSlots()), ItemStack.EMPTY);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LockerBE be) {
        ServerLogic.get().lockerTick(level, pos, state, be);
    }

    private void setOpen(BlockState state, boolean open) {
        if (level != null && state.getBlock() instanceof LockerBlock && state.getValue(LockerBlock.OPEN) != open) {
            level.setBlock(worldPosition, state.setValue(LockerBlock.OPEN, open), 3);
        }
    }

    public boolean viewed() {
        return openers.getOpenerCount() > 0;
    }

    public void recheckOpen() {
        if (!remove && level != null) openers.recheckOpeners(level, worldPosition, getBlockState());
    }

    @Override
    public void startOpen(Player player) {
        if (!remove && !player.isSpectator() && level != null) openers.incrementOpeners(player, level, worldPosition, getBlockState());
    }

    @Override
    public void stopOpen(Player player) {
        if (!remove && !player.isSpectator() && level != null) openers.decrementOpeners(player, level, worldPosition, getBlockState());
    }

    @Override
    public int shiftStamp() {
        return stockShift;
    }

    @Override
    public void setShiftStamp(int shift) {
        stockShift = shift;
        setChanged();
    }

    @Override
    public boolean expire() {
        if (level == null || viewed()) return false;
        if (!synced) return true;
        for (int i = 0; i < items.size(); i++) items.set(i, i < stock.size() ? stock.get(i).copy() : ItemStack.EMPTY);
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() instanceof LockerBlock block && block.skin().secure() && !state.getValue(LockerBlock.LOCKED)) {
            level.setBlock(worldPosition, state.setValue(LockerBlock.LOCKED, true), 3);
        }
        return true;
    }

    public void sync(int shift) {
        stock = NonNullList.withSize(items.size(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) stock.set(i, items.get(i).copy());
        synced = true;
        stockShift = shift;
        setChanged();
    }

    public int stockedStacks() {
        int count = 0;
        for (ItemStack stack : items) if (!stack.isEmpty()) count++;
        return count;
    }

    public Pending pending() {
        return pending;
    }

    public boolean pendingGranted() {
        return pendingGranted;
    }

    public long pendingDue() {
        return pendingDue;
    }

    public void beginRead(Pending action, boolean granted, String trim, long gameTime) {
        pending = action;
        pendingGranted = granted;
        pendingDue = gameTime + READ_TICKS;
        cardStart = gameTime;
        cardTrim = trim;
        changed();
    }

    public void beginHack(long gameTime) {
        pending = Pending.HACK;
        pendingGranted = true;
        pendingDue = gameTime + KeycardReaderBE.HACK_TICKS;
        cardStart = gameTime;
        cardTrim = KeycardReaderBE.HACK_ANIMATION;
        changed();
    }

    public void clearPending() {
        pending = Pending.NONE;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> list) {
        items = list;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        int rows = LockerSlots.rows(items.size());
        MenuType<ChestMenu> type = switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
        return new ChestMenu(type, id, inventory, this, rows);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        ListTag flags = new ListTag();
        for (AccessFlag flag : required) flags.add(StringTag.valueOf(flag.key()));
        tag.put("required", flags);
        tag.putBoolean("require_all", requireAll);
        tag.putBoolean("synced", synced);
        tag.putInt("stock_shift", stockShift);
        if (synced) {
            CompoundTag stockTag = new CompoundTag();
            ContainerHelper.saveAllItems(stockTag, stock, registries);
            tag.put("stock", stockTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("card_start")) {
            cardStart = tag.getLong("card_start");
            cardTrim = tag.getString("card_trim");
            return;
        }
        int needed = Math.max(items.size(), highestSlot(tag) + 1);
        if (synced || tag.contains("stock")) needed = Math.max(needed, highestSlot(tag.getCompound("stock")) + 1);
        int size = LockerSlots.normalize(needed);
        items = NonNullList.withSize(size, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        required.clear();
        for (Tag t : tag.getList("required", Tag.TAG_STRING)) AccessFlag.byKey(t.getAsString()).ifPresent(required::add);
        requireAll = tag.getBoolean("require_all");
        synced = tag.getBoolean("synced");
        stockShift = tag.contains("stock_shift") ? tag.getInt("stock_shift") : UNSTAMPED;
        if (synced) {
            stock = NonNullList.withSize(size, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound("stock"), stock, registries);
        } else {
            stock = null;
        }
    }

    private static int highestSlot(CompoundTag tag) {
        int highest = -1;
        for (Tag t : tag.getList("Items", Tag.TAG_COMPOUND)) highest = Math.max(highest, ((CompoundTag) t).getByte("Slot") & 255);
        return highest;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("card_start", cardStart);
        tag.putString("card_trim", cardTrim);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
