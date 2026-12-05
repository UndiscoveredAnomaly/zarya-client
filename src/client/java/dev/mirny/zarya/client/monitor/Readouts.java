package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.QpuStage;
import dev.mirny.zarya.common.Snapshot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Readouts {
    public static final int KEYS = 12;
    public static final int DEAD_CODE = 2;
    private static final int GLITCH_LIGHT = 0xFFE8E8F0;
    private static final int GLITCH_DARK = 0xFF020304;

    private static Snapshot lagged;
    private static long laggedAt;
    private static Snapshot cacheRaw;
    private static Snapshot cacheStats;
    private static Snapshot cacheView;

    private Readouts() {
    }

    static void reset() {
        lagged = null;
        cacheRaw = null;
        cacheStats = null;
        cacheView = null;
    }

    public static boolean affected(Snapshot raw) {
        return raw.monitorState() == Snapshot.MONITORS_ON && QpuStage.of(raw) != QpuStage.NONE;
    }

    public static boolean garbling(Snapshot raw) {
        return raw.monitorState() == Snapshot.MONITORS_ON && QpuStage.of(raw) == QpuStage.GARBLE;
    }

    public static Snapshot view(Snapshot raw) {
        return view(raw, System.nanoTime());
    }

    static Snapshot view(Snapshot raw, long nowNanos) {
        if (!affected(raw)) {
            lagged = null;
            return raw;
        }
        QpuStage stage = QpuStage.of(raw);
        if (stage == QpuStage.DEAD) return raw.withMonitorError(DEAD_CODE);
        if (lagged == null || nowNanos - laggedAt >= (long) (stage.lagSeconds() * 1e9)) {
            lagged = raw;
            laggedAt = nowNanos;
        }
        if (cacheRaw == raw && cacheStats == lagged && cacheView != null) return cacheView;
        Snapshot l = lagged;
        double nan = Double.NaN;
        boolean[] hit = new boolean[KEYS];
        if (stage == QpuStage.GARBLE) {
            for (int k : garbledKeys(raw.qpuSeed(), QpuStage.garbledCount(raw))) hit[k] = true;
        }
        double[] mass = l.massStress().clone();
        double[] gen = l.genFuel().clone();
        if (hit[8]) mass[0] = nan;
        if (hit[9]) mass[1] = nan;
        if (hit[10]) gen[0] = nan;
        if (hit[11]) gen[1] = nan;
        cacheRaw = raw;
        cacheStats = lagged;
        cacheView = raw.withReadouts(hit[0] ? nan : l.temp(), hit[1] ? nan : l.pressure(), hit[2] ? nan : l.stress(),
                hit[3] ? nan : l.integrity(), hit[4] ? nan : l.fuel(), hit[5] ? nan : l.powerMw(),
                hit[6] ? nan : l.reservoir(), hit[7] ? nan : l.demandMw(), mass, gen);
        return cacheView;
    }

    public static int[] garbledKeys(int seed, int count) {
        List<Integer> keys = new ArrayList<>();
        for (int i = 0; i < KEYS; i++) keys.add(i);
        Collections.shuffle(keys, new Random(seed * 0x9E3779B97F4A7C15L + 12345));
        int n = Math.max(0, Math.min(KEYS, count));
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = keys.get(i);
        return out;
    }

    public static Canvas canvas(Canvas painter, Snapshot raw) {
        Canvas c = garbling(raw) ? new GarbleCanvas(painter, raw.qpuSeed()) : painter;
        float tear = tear(raw);
        return tear != 0 ? new ShiftCanvas(c, tear) : c;
    }

    static float tear(Snapshot raw) {
        double age = raw.qpuGlitchAge();
        if (age < 0 || raw.monitorState() != Snapshot.MONITORS_ON) return 0;
        long slot = (long) (age * 9);
        return (float) (new Random(slot * 104729 + 17).nextDouble() - 0.5) * 36;
    }

    public static void glitch(Canvas c, Snapshot raw, int w, int h) {
        double age = raw.qpuGlitchAge();
        if (age < 0 || raw.monitorState() != Snapshot.MONITORS_ON) return;
        Random r = new Random((long) (age * 9) * 7919 + 31);
        c.layer(9);
        if (r.nextInt(5) == 0) {
            c.rect(0, 0, w, h, GLITCH_DARK);
            return;
        }
        for (int i = 0; i < 3; i++) {
            float bar = 4 + r.nextFloat() * 16;
            c.rect(0, r.nextFloat() * (h - bar), w, bar, i == 0 ? GLITCH_LIGHT : GLITCH_DARK);
        }
    }
}
