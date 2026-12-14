package dev.mirny.zarya.common.chat;

public final class IntercomSlide {
    public static final float TICKS = 6F;
    public static final float TRAVEL = 3F;

    private IntercomSlide() {
    }

    public static boolean done(float t) {
        return t >= TICKS;
    }

    public static float eased(float t) {
        float f = Math.max(0F, Math.min(1F, t / TICKS));
        return 1F - (1F - f) * (1F - f);
    }

    public static float seated(float t, boolean slidingIn) {
        float f = eased(t);
        return slidingIn ? f : 1F - f;
    }

    public static float pulledOut(float seated) {
        return (1F - seated) * TRAVEL;
    }
}
