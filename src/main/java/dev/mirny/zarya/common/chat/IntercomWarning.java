package dev.mirny.zarya.common.chat;

public final class IntercomWarning {
    public static final double RANGE = 2.0;
    public static final int CHECK_TICKS = 10;

    private IntercomWarning() {
    }

    public static boolean away(double distanceSq) {
        return distanceSq > RANGE * RANGE;
    }

    public static boolean shouldWarn(double distanceSq, boolean warned) {
        return away(distanceSq) && !warned;
    }

    public static boolean stillWarned(double distanceSq, boolean warned) {
        return warned && away(distanceSq);
    }
}
