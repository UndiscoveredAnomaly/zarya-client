package dev.mirny.zarya.client;

public final class SwitchgearLook {
    public static final double LEVER_TICKS = 10;
    public static final float NEEDLE_REST = -72;
    public static final double BLINK_SECONDS = 0.5;

    public enum Lamp {
        RED_DIM(0), RED_LIT(1), YELLOW_DIM(2), YELLOW_LIT(3);

        private final int tile;

        Lamp(int tile) {
            this.tile = tile;
        }

        public float u() {
            return tile * 32F / 256F;
        }

        public boolean lit() {
            return this == RED_LIT || this == YELLOW_LIT;
        }

        public boolean yellow() {
            return this == YELLOW_DIM || this == YELLOW_LIT;
        }
    }

    private SwitchgearLook() {
    }

    public static float stepLever(float shown, boolean connected, double ticks) {
        float target = connected ? 1F : 0F;
        if (shown < 0) return target;
        float step = (float) (ticks / LEVER_TICKS);
        if (shown < target) return Math.min(target, shown + step);
        return Math.max(target, shown - step);
    }

    public static float leverAngle(float progress, float trip, float reset) {
        return trip + (reset - trip) * ease(progress);
    }

    public static float leverY(float progress, float trip, float reset) {
        return trip + (reset - trip) * ease(progress);
    }

    private static float ease(float t) {
        float c = Math.max(0F, Math.min(1F, t));
        return c * c * (3 - 2 * c);
    }

    public static float needleTarget(int meter, double seconds, boolean live) {
        if (!live) return NEEDLE_REST;
        double phase = meter * 2.1;
        double wander = Math.sin(seconds * 1.7 + phase) * 0.5 + Math.sin(seconds * 4.3 + phase * 0.7) * 0.3 + Math.sin(seconds * 0.6 + phase) * 0.2;
        return (float) (10 + wander * 48);
    }

    public static float stepNeedle(float shown, float target, double ticks) {
        float k = (float) Math.min(1.0, ticks * 0.35);
        return shown + (target - shown) * k;
    }

    public static Lamp lens(boolean connected, boolean carrying, boolean available, double seconds) {
        if (connected) return carrying ? Lamp.RED_LIT : Lamp.RED_DIM;
        if (!available) return Lamp.RED_DIM;
        return ((long) Math.floor(seconds / BLINK_SECONDS)) % 2 == 0 ? Lamp.YELLOW_LIT : Lamp.YELLOW_DIM;
    }

    public static boolean dialLit(boolean connected, boolean carrying) {
        return connected && carrying;
    }
}
