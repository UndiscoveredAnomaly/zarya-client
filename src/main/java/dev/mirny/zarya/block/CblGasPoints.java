package dev.mirny.zarya.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

public final class CblGasPoints {
    public static final double[] LINE_MID = {24, 8, 8};
    public static final double[] LINE_RUPTURE = {41.4, 5.6, 8};
    public static final double[] LINE_WHEEL = {8, 1.5, 8};
    public static final double[] LINE_PIVOT = {8, 1.5, 8};
    public static final double[] EXHAUST_MOUTH = {8, 9.6, 9.6};
    public static final double[] EXHAUST_NORMAL = {0, Math.sqrt(0.5), Math.sqrt(0.5)};

    private CblGasPoints() {
    }

    public static float lineYaw(Direction facing) {
        return 180F - facing.toYRot();
    }

    public static Vec3 line(BlockPos middle, Direction facing, double[] model) {
        double a = Math.toRadians(lineYaw(facing));
        double x = (model[0] - LINE_MID[0]) / 16, y = (model[1] - LINE_MID[1]) / 16, z = (model[2] - LINE_MID[2]) / 16;
        double rx = x * Math.cos(a) + z * Math.sin(a);
        double rz = -x * Math.sin(a) + z * Math.cos(a);
        return new Vec3(middle.getX() + 0.5 + rx, middle.getY() + 0.5 + y, middle.getZ() + 0.5 + rz);
    }

    public static float exhaustYaw(Direction facing) {
        return -facing.toYRot();
    }

    private static double[] exhaustTurn(BlockState state, double x, double y, double z) {
        if (state.getValue(CblExhaustBlock.HALF) == Half.TOP) {
            x = -x;
            y = -y;
        }
        double a = Math.toRadians(exhaustYaw(state.getValue(CblExhaustBlock.FACING)));
        return new double[]{x * Math.cos(a) + z * Math.sin(a), y, -x * Math.sin(a) + z * Math.cos(a)};
    }

    public static Vec3 exhaustMouth(BlockPos pos, BlockState state) {
        double[] t = exhaustTurn(state, (EXHAUST_MOUTH[0] - 8) / 16, (EXHAUST_MOUTH[1] - 8) / 16, (EXHAUST_MOUTH[2] - 8) / 16);
        return new Vec3(pos.getX() + 0.5 + t[0], pos.getY() + 0.5 + t[1], pos.getZ() + 0.5 + t[2]);
    }

    public static Vec3 exhaustNormal(BlockState state) {
        double[] t = exhaustTurn(state, EXHAUST_NORMAL[0], EXHAUST_NORMAL[1], EXHAUST_NORMAL[2]);
        return new Vec3(t[0], t[1], t[2]);
    }
}
