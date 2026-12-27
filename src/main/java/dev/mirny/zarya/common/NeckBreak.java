package dev.mirny.zarya.common;

public final class NeckBreak {
    public static final int TWIST = 12;
    public static final int SWING = 30;
    public static final int TOSS = 36;
    public static final int ROOTED = 46;
    public static final int LIE = 110;
    private static final int PULLED = 8;
    private static final int PUSH_FROM = 19;
    private static final int PUSH_TO = 27;
    private static final float SWING_DEGREES = 75F;

    private NeckBreak() {
    }

    public static float ease(float t) {
        float c = Math.max(0F, Math.min(1F, t));
        return c * c * (3F - 2F * c);
    }

    public static float pull(float ticks) {
        if (ticks < 0) return 0F;
        return ease(ticks / PULLED) * (1F - ease((ticks - PUSH_FROM) / (PUSH_TO - PUSH_FROM)));
    }

    public static float swing(float ticks) {
        return SWING_DEGREES * ease((ticks - SWING) / (TOSS - SWING));
    }

    public static float limp(float ticks) {
        return ease((ticks - TWIST) / 3F);
    }

    public static float sway(float ticks) {
        float t = ticks - TWIST;
        return t <= 0 ? 0F : (float) (Math.exp(-t / 14.0) * Math.sin(t * 0.55));
    }
}
