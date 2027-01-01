package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.AuthAction;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class KeycardAuthBE extends BlockEntity implements ShiftStamped {
    private ItemStack card = ItemStack.EMPTY;
    private UUID inserter;
    private ItemStack slideOut = ItemStack.EMPTY;
    private long slideStart = Long.MIN_VALUE / 2;
    public static final int MESSAGE_TICKS = 32;
    private AuthAction request;
    private boolean sender;
    private long until;
    private boolean protection = true;
    private String title = "";
    private String line = "";
    private boolean bad;
    private long saidAt = Long.MIN_VALUE / 2;
    private int shiftStamp;

    public KeycardAuthBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.KEYCARD_AUTH_BE.get(), pos, state);
    }

    public ItemStack card() {
        return card;
    }

    public UUID inserter() {
        return inserter;
    }

    public void setCard(ItemStack stack, UUID by) {
        card = stack;
        inserter = stack.isEmpty() ? null : by;
        changed();
    }

    public void setCard(ItemStack stack) {
        card = stack;
        inserter = null;
        changed();
    }

    public AuthAction request() {
        return request;
    }

    public boolean sender() {
        return sender;
    }

    public long until() {
        return until;
    }

    public boolean protection() {
        return protection;
    }

    public boolean talking(long now) {
        return now - saidAt < MESSAGE_TICKS && !title.isEmpty();
    }

    public String title() {
        return title;
    }

    public String line() {
        return line;
    }

    public boolean bad() {
        return bad;
    }

    public void say(String title, String line, boolean bad, long now) {
        this.title = title;
        this.line = line;
        this.bad = bad;
        saidAt = now;
        changed();
    }

    public void setDisplay(AuthAction action, boolean from, long end, boolean protectedNow) {
        if (action == request && from == sender && protectedNow == protection) return;
        request = action;
        sender = from;
        until = end;
        protection = protectedNow;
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
        tag.putInt("request", request == null ? -1 : request.ordinal());
        tag.putBoolean("sender", sender);
        tag.putLong("until", until);
        tag.putBoolean("protection", protection);
        tag.putString("title", title);
        tag.putString("line", line);
        tag.putBoolean("bad", bad);
        tag.putLong("said", saidAt);
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        card = tag.contains("card") ? ItemStack.parseOptional(registries, tag.getCompound("card")) : ItemStack.EMPTY;
        inserter = tag.hasUUID("inserter") ? tag.getUUID("inserter") : null;
        shiftStamp = tag.getInt(KEY);
        request = tag.contains("request") ? AuthAction.at(tag.getInt("request")) : null;
        sender = tag.getBoolean("sender");
        until = tag.getLong("until");
        protection = !tag.contains("protection") || tag.getBoolean("protection");
        title = tag.getString("title");
        line = tag.getString("line");
        bad = tag.getBoolean("bad");
        saidAt = tag.contains("said") ? tag.getLong("said") : Long.MIN_VALUE / 2;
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

    public static void tick(Level level, BlockPos pos, BlockState state, KeycardAuthBE be) {
        if (level.isClientSide) return;
        ServerLogic.get().shiftRefresh(level, be);
        ServerLogic.get().keycardAuthTick(level, pos, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        if (inserter != null) tag.putUUID("inserter", inserter);
        tag.putInt(KEY, shiftStamp);
    }
}
