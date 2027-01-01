package dev.mirny.zarya.block;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ColumnShape;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CoreColumnBE extends BlockEntity {
    private double ram = Double.NaN;
    private double before = ColumnShape.PARKED;

    public CoreColumnBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.CORE_COLUMN_BE.get(), pos, state);
    }

    public boolean upper() {
        return ((CoreColumnBlock) getBlockState().getBlock()).upper();
    }

    public double ram() {
        return Double.isNaN(ram) ? ColumnShape.PARKED : ram;
    }

    public double ram(float partialTick) {
        return Mth.lerp(partialTick, before, ram());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) CoreColumns.add(level, this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) CoreColumns.remove(level, this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CoreColumnBE be) {
        double want = level.isClientSide ? shown(be.upper()) : ServerLogic.get().columnReach(level, be.upper());
        if (Double.isNaN(be.ram)) be.ram = want;
        be.before = be.ram;
        be.ram = ColumnShape.moved(be.ram, want);
        CoreColumns.push(level, be);
    }

    private static double shown(boolean upper) {
        PlantView v = ClientPlant.get();
        return ColumnShape.reach(v.mode() == 1, v.get(upper ? PlantValue.GAP_UPPER : PlantValue.GAP_LOWER) + v.get(PlantValue.CORE_SIZE));
    }
}
