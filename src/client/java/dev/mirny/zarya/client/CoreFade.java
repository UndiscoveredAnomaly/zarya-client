package dev.mirny.zarya.client;

final class CoreFade {
    static final double SECONDS = 1.5;
    private static final double GAP = 0.5;

    private double level;
    private double phase;
    private double last = Double.NaN;

    void update(boolean lit, double time, double speed) {
        update(lit, time, speed, false);
    }

    void update(boolean lit, double time, double speed, boolean instant) {
        double goal = lit ? 1 : 0;
        if (Double.isNaN(last) || time < last || time - last > GAP) {
            level = goal;
        } else if (instant && lit) {
            level = 1;
            phase += (time - last) * speed;
        } else {
            double dt = time - last;
            double step = dt / SECONDS;
            level = level < goal ? Math.min(goal, level + step) : Math.max(goal, level - step);
            phase += dt * speed;
        }
        last = time;
    }

    float level() {
        return (float) level;
    }

    double phase() {
        return phase;
    }
}
