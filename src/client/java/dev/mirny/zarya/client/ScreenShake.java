package dev.mirny.zarya.client;

import java.util.ArrayList;
import java.util.List;

public final class ScreenShake {
    public record Spec(float amplitude, float duration, float frequency, float decay) {
    }

    static final double ATTACK = 0.03;
    static final double ROLL_SHARE = 0.5;
    static final double MAX_DEGREES = 12;

    private static final class Active {
        final Spec spec;
        final double scale;
        final double start;
        final int seed;

        Active(Spec spec, double scale, double start, int seed) {
            this.spec = spec;
            this.scale = scale;
            this.start = start;
            this.seed = seed;
        }
    }

    private final List<Active> active = new ArrayList<>();
    private int seeds;

    public void add(Spec spec, double scale, double now) {
        if (spec.amplitude() <= 0 || spec.duration() <= 0 || scale <= 0) return;
        active.add(new Active(spec, scale, now, seeds++));
    }

    public void clear() {
        active.clear();
    }

    public int count() {
        return active.size();
    }

    public void sample(double now, float[] out) {
        double pitch = 0;
        double yaw = 0;
        double roll = 0;
        for (int i = active.size() - 1; i >= 0; i--) {
            Active a = active.get(i);
            double age = now - a.start;
            if (age >= a.spec.duration()) {
                active.remove(i);
                continue;
            }
            if (age < 0) continue;
            double strength = a.spec.amplitude() * a.scale * envelope(a.spec, age);
            double x = age * a.spec.frequency();
            pitch += strength * noise(a.seed * 3, x);
            yaw += strength * noise(a.seed * 3 + 1, x);
            roll += strength * ROLL_SHARE * noise(a.seed * 3 + 2, x);
        }
        out[0] = (float) clamp(pitch);
        out[1] = (float) clamp(yaw);
        out[2] = (float) clamp(roll);
    }

    public static double envelope(Spec spec, double age) {
        if (age < 0 || age >= spec.duration()) return 0;
        double up = Math.min(1, age / ATTACK);
        double down = Math.pow(1 - age / spec.duration(), Math.max(0.1, spec.decay()));
        return up * down;
    }

    static double noise(int seed, double x) {
        double floor = Math.floor(x);
        int i = (int) floor;
        double f = x - floor;
        double s = f * f * (3 - 2 * f);
        double a = CoreMesh.hash(seed, i) * 2 - 1;
        double b = CoreMesh.hash(seed, i + 1) * 2 - 1;
        return a + (b - a) * s;
    }

    private static double clamp(double v) {
        return Math.max(-MAX_DEGREES, Math.min(MAX_DEGREES, v));
    }
}
