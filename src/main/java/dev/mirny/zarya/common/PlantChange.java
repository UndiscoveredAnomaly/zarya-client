package dev.mirny.zarya.common;

import java.util.Arrays;

public record PlantChange(boolean full, int[] at, float[] values, int[] controlAt, byte[] controls, long flags, int firstTrip, int testing,
                          long[] alarms, long[] acked, long[] silenced, long[] blocked) {
    private static final double CLOSE = 2e-4;
    private static final long[] SAME = new long[0];

    public static PlantChange full(PlantView v) {
        int[] at = new int[v.values().length];
        int[] controlAt = new int[v.controls().length];
        Arrays.setAll(at, i -> i);
        Arrays.setAll(controlAt, i -> i);
        return new PlantChange(true, at, v.values(), controlAt, v.controls(), v.flags(), v.firstTrip(), v.testing(), v.alarms(), v.acked(), v.silenced(), v.blocked());
    }

    public static PlantChange since(PlantView sent, PlantView now) {
        int[] at = new int[now.values().length];
        float[] values = new float[at.length];
        int n = 0;
        for (int i = 0; i < at.length; i++) {
            if (!differs(sent.values()[i], now.values()[i])) continue;
            at[n] = i;
            values[n++] = now.values()[i];
        }
        int[] controlAt = new int[now.controls().length];
        byte[] controls = new byte[controlAt.length];
        int c = 0;
        for (int i = 0; i < controlAt.length; i++) {
            if (sent.controls()[i] == now.controls()[i]) continue;
            controlAt[c] = i;
            controls[c++] = now.controls()[i];
        }
        return new PlantChange(false, Arrays.copyOf(at, n), Arrays.copyOf(values, n), Arrays.copyOf(controlAt, c), Arrays.copyOf(controls, c),
                now.flags(), now.firstTrip(), now.testing(), Arrays.equals(sent.alarms(), now.alarms()) ? SAME : now.alarms(), Arrays.equals(sent.acked(), now.acked()) ? SAME : now.acked(),
                Arrays.equals(sent.silenced(), now.silenced()) ? SAME : now.silenced(),
                Arrays.equals(sent.blocked(), now.blocked()) ? SAME : now.blocked());
    }

    private static boolean differs(float a, float b) {
        return a != b && (a == 0 || b == 0 || Math.abs(a - b) > CLOSE * Math.max(0.01, Math.abs(a)));
    }

    public PlantView onto(PlantView base) {
        float[] v = base.values().clone();
        byte[] c = base.controls().clone();
        for (int i = 0; i < at.length; i++) v[at[i]] = values[i];
        for (int i = 0; i < controlAt.length; i++) c[controlAt[i]] = controls[i];
        return new PlantView(v, c, flags, firstTrip, alarms.length == 0 ? base.alarms() : alarms, acked.length == 0 ? base.acked() : acked,
                silenced.length == 0 ? base.silenced() : silenced, testing, blocked.length == 0 ? base.blocked() : blocked);
    }
}
