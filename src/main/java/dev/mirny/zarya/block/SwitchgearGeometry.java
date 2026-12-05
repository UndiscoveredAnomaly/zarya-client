package dev.mirny.zarya.block;

public final class SwitchgearGeometry {
    public static final double WIDTH = 32;
    public static final double HEIGHT = 48;
    public static final double DEPTH = 16;
    public static final double LEVER_X0 = WIDTH - 10.2;
    public static final double LEVER_X1 = WIDTH - 2.4;
    public static final double LEVER_Y0 = 21.5;
    public static final double LEVER_Y1 = 37.5;
    public static final double LEVER_Z_MAX = 7;

    private SwitchgearGeometry() {
    }

    public static double[] toModel(double dx, double dy, double dz, float facingYRot) {
        double a = Math.toRadians(180 - facingYRot);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double x = dx * c - dz * s;
        double z = dx * s + dz * c;
        return new double[]{16 * (x + 0.5), 16 * (dy + 0.5), 16 * (z + 0.5)};
    }

    public static boolean overLever(double x, double y, double z) {
        return x >= LEVER_X0 && x <= LEVER_X1 && y >= LEVER_Y0 && y <= LEVER_Y1 && z <= LEVER_Z_MAX;
    }
}
