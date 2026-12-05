package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MassCoilBE;
import dev.mirny.zarya.block.MrsaExhaustBE;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientLogicImpl implements ClientLogic {
    @Override
    public void pull(double x, double y, double z, double limit) {
        ClientPull.apply(x, y, z, limit);
    }

    @Override
    public void shockwave() {
        Shockwaves.trigger();
    }

    @Override
    public void zones(List<ZoneMap.Entry> entries) {
        ClientZones.setZones(entries);
    }

    @Override
    public void zoneBorders(String filter) {
        ClientZones.setBorders(filter);
    }

    @Override
    public void zoneSelection(String dimension, BlockPos a, BlockPos b) {
        ClientZones.setSelection(dimension, a, b);
    }

    @Override
    public void rackTick(Level level, BlockPos pos, BlockState state, RackBE be) {
        RackEffects.tick(level, pos, state, be);
    }

    @Override
    public void massCoilTick(Level level, BlockPos pos, BlockState state, MassCoilBE be) {
        MassCoilEffects.tick(level, pos, state, be);
    }

    @Override
    public void mrsaExhaustTick(Level level, BlockPos pos, BlockState state, MrsaExhaustBE be) {
        MrsaExhaustEffects.tick(level, pos, state, be);
    }
}
