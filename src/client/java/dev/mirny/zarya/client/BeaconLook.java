package dev.mirny.zarya.client;

import dev.mirny.zarya.common.AlertCode;

public final class BeaconLook {
    public record Frame(float level, float lens, float angle, boolean sweeping) {
    }

    private static final float OFF_LENS = 0.2F;
    private static final float FLICKER_LOW = 0.12F;
    private static final double FLICKER_STEP = 0.125;
    private static final double FLICKER_ON = 0.65;
    private static final double SWEEP_SHARPNESS = 5;

    private BeaconLook() {
    }

    public static Frame frame(AlertCode code, double time, double phaseDeg, double viewDeg) {
        double period = Math.max(code.period(), 0.001);
        switch (code.pattern()) {
            case ROTATE, ROTATE_FLASH -> {
                double angle = phaseDeg + 360 * time / period;
                float sweep = (float) Math.max(flash(angle, viewDeg), flash(angle + 180, viewDeg));
                return new Frame(1, OFF_LENS + (1 - OFF_LENS) * sweep, (float) (angle % 360), true);
            }
            case PULSE -> {
                float level = (float) (0.15 + 0.85 * (0.5 + 0.5 * Math.sin(2 * Math.PI * time / period + Math.toRadians(phaseDeg))));
                return new Frame(level, level, (float) phaseDeg, false);
            }
            case STEADY -> {
                return new Frame(1, 1, (float) phaseDeg, false);
            }
            case FLICKER -> {
                long step = (long) Math.floor(time / FLICKER_STEP) + (long) (phaseDeg * 1000);
                float level = unit(step) < FLICKER_ON ? 1 : FLICKER_LOW;
                return new Frame(level, level, (float) phaseDeg, false);
            }
            default -> {
                return new Frame(0, 0, (float) phaseDeg, false);
            }
        }
    }

    public static double flash(double beamDeg, double viewDeg) {
        return Math.pow(Math.max(0, Math.cos(Math.toRadians(beamDeg - viewDeg))), SWEEP_SHARPNESS);
    }

    public static double viewAngle(double x, double z) {
        return Math.toDegrees(Math.atan2(-z, x));
    }

    public static int textureIndex(String[] names, String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name) || names[i].endsWith("/" + name + ".png")) return i;
        }
        return -1;
    }

    public static double unit(long seed) {
        long h = seed * 0x9E3779B97F4A7C15L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h >>> 11) / (double) (1L << 53);
    }
}
