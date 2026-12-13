package dev.mirny.zarya.common;

public final class PlayerHealth {
    public static final float VANILLA_MAX = 20.0F;
    public static final float MAX = 100.0F;
    public static final float EXTRA = MAX - VANILLA_MAX;
    public static final float DAMAGE_FACTOR = MAX / VANILLA_MAX;

    private PlayerHealth() {
    }

    public static float scaleDamage(float amount) {
        float scaled = amount * DAMAGE_FACTOR;
        return Float.isInfinite(scaled) ? Float.MAX_VALUE : scaled;
    }

    public static float rescaleHealth(float health) {
        return Math.min(health * DAMAGE_FACTOR, MAX);
    }
}
