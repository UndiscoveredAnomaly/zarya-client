package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FuelLineBE extends BlockEntity {
    public static final float TURNS = 3F;

    public float turn;
    public boolean burst;
    public boolean venting;
    public Object serverState;

    private float shown;
    private double shownAt = Double.NaN;

    public FuelLineBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.FUEL_LINE_BE.get(), pos, state);
    }

    public FuelLineBlock block() {
        return (FuelLineBlock) getBlockState().getBlock();
    }

    public int port() {
        return block().port();
    }

    public void press(ServerPlayer player) {
        ServerLogic.get().fuelLinePress(this, player);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FuelLineBE be) {
        ServerLogic.get().fuelLineTick(level, pos, state, be);
    }

    public float shownTurn(double now) {
        if (Double.isNaN(shownAt) || Math.abs(turn - shown) > 0.5F) {
            shown = turn;
        } else {
            double dt = Math.max(0, Math.min(now - shownAt, 10));
            shown += (float) ((turn - shown) * (1 - Math.exp(-dt / 2.5)));
        }
        shownAt = now;
        return shown;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("turn", turn);
        tag.putBoolean("burst", burst);
        tag.putBoolean("venting", venting);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        turn = tag.getFloat("turn");
        burst = tag.getBoolean("burst");
        venting = tag.getBoolean("venting");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
