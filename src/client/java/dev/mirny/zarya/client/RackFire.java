package dev.mirny.zarya.client;

import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;

public final class RackFire {
    static final double SMOKE_FROM = 6;
    static final double SMOKE_SPREAD = 150;
    static final double FLAME_DELAY = 20;
    static final double FLAME_SPREAD = 150;
    static final double RAMP = 45;
    static final float SMOKE_MIN = 4F;
    static final float SMOKE_MAX = 16F;
    static final float FLAME_MIN = 8F;
    static final float FLAME_MAX = 40F;
    static final float SPARKS = 3F;
    static final float P4_FACTOR = 1.8F;
    static final double FLICKER = 2;

    private RackFire() {
    }

    public record Burn(float smoke, float flame, float sparks) {
        public static final Burn NONE = new Burn(0, 0, 0);

        public boolean none() {
            return smoke <= 0 && flame <= 0 && sparks <= 0;
        }
    }

    public static double sinceP3(Snapshot s, double p4Clock) {
        if (s.outcome() != Outcome.NONE.ordinal() || Double.isInfinite(p4Clock)) return -1;
        return Math.max(0, ReactorConstants.P3_LENGTH + p4Clock);
    }

    public static double unit(long pos, int salt) {
        long h = pos * 0x9E3779B97F4A7C15L + (salt + 1) * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        h *= 0x94D049BB133111EBL;
        h ^= h >>> 32;
        return (h >>> 11) * (1.0 / (1L << 53));
    }

    public static double smokeStart(long pos) {
        return SMOKE_FROM + unit(pos, 1) * SMOKE_SPREAD;
    }

    public static double flameStart(long pos) {
        return smokeStart(pos) + FLAME_DELAY + unit(pos, 2) * FLAME_SPREAD;
    }

    public static double sparkStart(long pos) {
        return (smokeStart(pos) + flameStart(pos)) / 2;
    }

    public static boolean lightsOn(long pos, double t, double time) {
        if (t < 0) return true;
        double left = flameStart(pos) - t;
        if (left > FLICKER) return true;
        if (left <= 0) return false;
        return unit(pos ^ (long) Math.floor(time * 14) * 0x9E3779B1L, 3) < left / FLICKER;
    }

    public static Burn of(long pos, double t) {
        if (t < 0) return Burn.NONE;
        float p4 = t > ReactorConstants.P3_LENGTH ? P4_FACTOR : 1F;
        float smoke = ramp(t - smokeStart(pos), SMOKE_MIN, SMOKE_MAX) * p4;
        float flame = ramp(t - flameStart(pos), FLAME_MIN, FLAME_MAX) * p4;
        float sparks = t >= sparkStart(pos) ? SPARKS * p4 : 0;
        return new Burn(smoke, flame, sparks);
    }

    private static float ramp(double age, float lo, float hi) {
        if (age < 0) return 0;
        double u = Math.min(1, age / RAMP);
        return (float) (lo + (hi - lo) * u);
    }
}
