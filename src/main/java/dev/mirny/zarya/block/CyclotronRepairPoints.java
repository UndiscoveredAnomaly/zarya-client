package dev.mirny.zarya.block;

import dev.mirny.zarya.common.CyclotronParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class CyclotronRepairPoints {
    private static final double[] LEAK = {24, 8, 5.4};
    private static final double[] JUNCTION = {6.75, 9, 12.6};
    private static final double[] CABLES = {8, 2.4, 8};
    private static final double[] RF = {24, 21, -1};

    private CyclotronRepairPoints() {
    }

    public static float yaw(Direction facing) {
        return 180F - facing.toYRot();
    }

    public static double[] source(CyclotronParts.Kind kind) {
        return switch (kind) {
            case PIPE -> LEAK;
            case JUNCTION -> JUNCTION;
            case CABLES -> CABLES;
            case RF_DRIVE -> RF;
        };
    }

    public static Vec3 world(BlockPos master, Direction facing, CyclotronParts.Kind kind, double[] model) {
        double a = Math.toRadians(yaw(facing));
        double x = model[0] / 16 - kind.masterPart() - 0.5, y = model[1] / 16 - 0.5, z = model[2] / 16 - 0.5;
        double rx = x * Math.cos(a) + z * Math.sin(a);
        double rz = -x * Math.sin(a) + z * Math.cos(a);
        return new Vec3(master.getX() + 0.5 + rx, master.getY() + 0.5 + y, master.getZ() + 0.5 + rz);
    }

    public static Vec3 source(BlockPos master, Direction facing, CyclotronParts.Kind kind) {
        return world(master, facing, kind, source(kind));
    }
}
