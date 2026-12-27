package dev.mirny.zarya.common;

public final class HeldPose {
    public static final int LIFT_TICKS = 8;
    public static final double REACH = 4.5;
    public static final double FORWARD = 0.95;
    private static final double NECK = 2.05;
    private static final double NECK_OF_EYES = 0.88;

    private HeldPose() {
    }

    public static double lift(int ticks) {
        double t = Math.max(0.0, Math.min(1.0, ticks / (double) LIFT_TICKS));
        return t * t * (3.0 - 2.0 * t);
    }

    public static double feet(double eyeHeight, int ticks) {
        return Math.max(0.0, NECK - eyeHeight * NECK_OF_EYES) * lift(ticks);
    }
}
