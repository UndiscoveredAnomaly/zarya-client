package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.Linkable;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WallButtonBE extends BlockEntity implements Linkable, ShiftStamped {
    public boolean toggle = true;
    public int pulseTicks = 60;
    public boolean on;
    public long until;
    public boolean remote;
    public BlockPos target;
    public boolean sent;
    public long pressedAt = Long.MIN_VALUE / 2;
    private int linkId;
    private int shiftStamp;

    public WallButtonBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.WALL_BUTTON_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WallButtonBE be) {
        ServerLogic.get().buttonTick(level, pos, state, be);
    }

    @Override
    public int linkId() {
        return linkId;
    }

    @Override
    public void setLinkId(int id) {
        linkId = id;
        setChanged();
    }

    @Override
    public boolean linkStartsOn() {
        return toggle && on;
    }

    @Override
    public String linkLabel() {
        return "button";
    }

    @Override
    public void unlinked() {
        on = toggle && getBlockState().getValue(WallButtonBlock.POWERED);
        until = 0;
        setLinkId(0);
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
        on = false;
        until = 0;
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("toggle", toggle);
        tag.putInt("pulse_ticks", pulseTicks);
        tag.putBoolean("on", on);
        tag.putLong("until", until);
        tag.putInt("link", linkId);
        tag.putBoolean("remote", remote);
        tag.putBoolean("sent", sent);
        if (target != null) tag.put("target", NbtUtils.writeBlockPos(target));
        tag.putInt(KEY, shiftStamp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        toggle = !tag.contains("toggle") || tag.getBoolean("toggle");
        pulseTicks = tag.contains("pulse_ticks") ? tag.getInt("pulse_ticks") : 60;
        on = tag.getBoolean("on");
        until = tag.getLong("until");
        linkId = tag.getInt("link");
        remote = tag.getBoolean("remote");
        sent = tag.getBoolean("sent");
        target = NbtUtils.readBlockPos(tag, "target").orElse(null);
        shiftStamp = tag.getInt(KEY);
    }
}
