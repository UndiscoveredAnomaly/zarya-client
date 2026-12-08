package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.CyclotronRecipes;
import dev.mirny.zarya.common.CyclotronStates;
import dev.mirny.zarya.common.CyclotronView;

public final class CyclotronBeamLook {
    public record Beam(float level, int rgb) {
        public static final Beam OFF = new Beam(0F, 0);

        public boolean lit() {
            return level > 0.01F;
        }
    }

    static final int COLD = 0x4E6BFF;
    static final int HOT = 0xFFF4E8;
    static final int FAULT_START = 0xFFB070;
    static final int FAULT_END = 0xFFFFFF;
    static final double HOTTEST = 5800;
    static final float RUN_MIN = 0.35F;
    static final float RUN_SPAN = 0.5F;
    static final float FAULT_MIN = 0.55F;
    static final float FAULT_SPAN = 1.45F;
    static final double FAULT_CURVE = 3;
    static final double STROBE_FROM = 20;
    static final double STROBE_HZ = 2.5;
    static final double FLICKER_HZ = 11;

    private CyclotronBeamLook() {
    }

    public static Beam of(CyclotronView v, double seconds) {
        if (v.state() == CyclotronStates.RUNNING) return running(v, seconds);
        if (v.state() == CyclotronStates.FAULT) return fault(Math.max(0, v.fault()), seconds);
        return Beam.OFF;
    }

    static Beam running(CyclotronView v, double seconds) {
        double heat = clamp((v.temp() - CyclotronRecipes.AMBIENT) / (HOTTEST - CyclotronRecipes.AMBIENT));
        float level = (float) (RUN_MIN + RUN_SPAN * heat);
        double stray = clamp(v.stray() * 2);
        if (stray > 0) level *= (float) (1 - 0.4 * stray * noise(seconds * FLICKER_HZ));
        return new Beam(level, mix(COLD, HOT, heat));
    }

    static Beam fault(double age, double seconds) {
        double t = clamp(age / CyclotronParts.BLAST_AT);
        double ramp = (Math.exp(FAULT_CURVE * t) - 1) / (Math.exp(FAULT_CURVE) - 1);
        float level = (float) (FAULT_MIN + FAULT_SPAN * ramp);
        level *= (float) (1 + 0.08 * Math.sin(age * 40) * t);
        if (age >= STROBE_FROM) level *= (float) (Math.sin(2 * Math.PI * STROBE_HZ * seconds) >= 0 ? 1 : 0.6);
        return new Beam(level, mix(FAULT_START, FAULT_END, ramp));
    }

    static double noise(double x) {
        return 0.5 + 0.5 * Math.sin(x) * Math.sin(x * 2.3 + 1.1);
    }

    static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    static int mix(int a, int b, double t) {
        int r = (int) Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return r << 16 | g << 8 | bl;
    }
}
