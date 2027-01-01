package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;

public final class ColumnShape {
    public static final int DISTANCE = 13;
    public static final double PARKED = 6;
    public static final double STEP = 0.04;
    private static final double[][] COLLAR = {{0, 13, 60}, {13, 48, 50}};
    private static final double[][] RAM = {{8, 113, 33}, {113, 127, 36}, {127, 140, 31}, {140, 158, 26}, {158, 168, 21}, {168, 184, 17.5}, {184, 200, 13.5}, {200, 208, 11}, {208, 216, 6}};
    private static final double[][] ROUND = {{1, 0.42}, {0.42, 1}, {0.74, 0.74}};

    private ColumnShape() {
    }

    public static double reach(boolean injecting, double tip) {
        return injecting ? Math.max(0, Math.min(PARKED, tip)) : PARKED;
    }

    public static double moved(double now, double want) {
        return now + Math.max(-STEP, Math.min(STEP, want - now));
    }

    public static List<double[]> boxes(boolean upper, double ram) {
        List<double[]> out = new ArrayList<>();
        for (double[] s : COLLAR) slice(out, upper, s[0] / 16, s[1] / 16, s[2] / 16);
        for (double[] s : RAM) slice(out, upper, s[0] / 16 - ram, s[1] / 16 - ram, s[2] / 16);
        return out;
    }

    private static void slice(List<double[]> out, boolean upper, double low, double high, double radius) {
        double y0 = upper ? 1 - high : low;
        double y1 = upper ? 1 - low : high;
        for (double[] r : ROUND) out.add(new double[]{0.5 - radius * r[0], y0, 0.5 - radius * r[1], 0.5 + radius * r[0], y1, 0.5 + radius * r[1]});
    }
}
