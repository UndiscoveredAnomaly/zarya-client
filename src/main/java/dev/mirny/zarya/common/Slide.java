package dev.mirny.zarya.common;

public final class Slide {
    public static final int TICKS = 30;

    private Slide() {
    }

    public static float eased(double age) {
        float t = (float) Math.max(0, Math.min(1, age / TICKS));
        return t * t * (3 - 2 * t);
    }
}
