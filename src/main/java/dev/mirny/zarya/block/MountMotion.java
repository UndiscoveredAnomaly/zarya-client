package dev.mirny.zarya.block;

public final class MountMotion {
    public static final int PULL_TICKS = 10;
    public static final int SLIDE_TICKS = 10;
    public static final float OUT = 9.5F;

    private MountMotion() {
    }

    public static float smooth(float t) {
        t = clamp(t);
        return t * t * (3 - 2 * t);
    }

    public static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }

    public static float pull(long start, double now) {
        return start < 0 ? 0 : clamp((float) ((now - start) / PULL_TICKS));
    }

    public static boolean pulling(long start, long now) {
        return start >= 0 && now < start + PULL_TICKS;
    }

    public static float slideIn(double start, double now) {
        return clamp((float) ((now - start) / SLIDE_TICKS));
    }

    public static float offset(float pull, float slideIn) {
        return -OUT * smooth(pull) - OUT * (1 - smooth(slideIn));
    }
}
