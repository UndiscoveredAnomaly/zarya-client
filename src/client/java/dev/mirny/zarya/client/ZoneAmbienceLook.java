package dev.mirny.zarya.client;

public final class ZoneAmbienceLook {
    public static final double FADE_SECONDS = 5.0;
    public static final double TICK_SECONDS = 0.05;

    private ZoneAmbienceLook() {
    }

    public static float fade(float level, boolean inZone) {
        float step = (float) (TICK_SECONDS / FADE_SECONDS);
        return inZone ? Math.min(1F, level + step) : Math.max(0F, level - step);
    }
}
