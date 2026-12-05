package dev.mirny.zarya.client;

public final class RackCulling {
    public static final double MAX_DISTANCE = 40;
    public static final double ALWAYS_NEAR = 6;
    public static final double CONE = 0.29;

    private RackCulling() {
    }

    public static boolean worthIt(double rx, double ry, double rz, double ex, double ey, double ez, double lx, double ly, double lz) {
        double dx = rx - ex;
        double dy = ry - ey;
        double dz = rz - ez;
        double d2 = dx * dx + dy * dy + dz * dz;
        if (d2 > MAX_DISTANCE * MAX_DISTANCE) return false;
        if (d2 <= ALWAYS_NEAR * ALWAYS_NEAR) return true;
        double d = Math.sqrt(d2);
        return (dx * lx + dy * ly + dz * lz) / d >= CONE;
    }
}
