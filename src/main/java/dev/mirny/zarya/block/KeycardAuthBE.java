package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.ServerLogic;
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

public class KeycardAuthBE extends BlockEntity {
    private ItemStack card = ItemStack.EMPTY;
    private UUID inserter;
    private ItemStack slideOut = ItemStack.EMPTY;
    private long slideStart = Long.MIN_VALUE / 2;
    private AlertCode displayCode;
    private boolean displaySender;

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

    public AlertCode displayCode() {
        return displayCode;
    }

    public boolean displaySender() {
        return displaySender;
    }

    public void setDisplay(AlertCode code, boolean sender) {
        if (code == displayCode && sender == displaySender) return;
        displayCode = code;
        displaySender = sender;
        changed();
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
        tag.putInt("show", displayCode == null ? -1 : displayCode.ordinal());
        tag.putBoolean("sender", displaySender);
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        card = tag.contains("card") ? ItemStack.parseOptional(registries, tag.getCompound("card")) : ItemStack.EMPTY;
        inserter = tag.hasUUID("inserter") ? tag.getUUID("inserter") : null;
        int show = tag.contains("show") ? tag.getInt("show") : -1;
        displayCode = show >= 0 && show < AlertCode.values().length ? AlertCode.values()[show] : null;
        displaySender = tag.getBoolean("sender");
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
        ServerLogic.get().keycardAuthTick(level, pos, be);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!card.isEmpty()) tag.put("card", card.save(registries));
        if (inserter != null) tag.putUUID("inserter", inserter);
    }
}
