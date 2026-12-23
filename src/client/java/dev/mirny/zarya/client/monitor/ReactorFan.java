package dev.mirny.zarya.client.monitor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class ReactorFan {
    static final String[] CODES = {"NU", "ND", "EU", "ED", "SU", "SD", "WU", "WD"};
    private static final double YAW = 0.42;
    private static final double PITCH = 0.2;
    private static final double FOCAL = 5;

    record Laser(boolean lit, boolean tripped, boolean shown) {
    }

    private ReactorFan() {
    }

    static double[] dir(int i) {
        double a = Math.toRadians((i / 2) * 90);
        double[] v = {Math.sin(a), i % 2 == 0 ? -1 : 1, -Math.cos(a)};
        double m = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new double[]{v[0] / m, v[1] / m, v[2] / m};
    }

    static float[] project(float cx, float cy, float u, double x, double y, double z) {
        double c1 = Math.cos(YAW);
        double s1 = Math.sin(YAW);
        double cp = Math.cos(PITCH);
        double sp = Math.sin(PITCH);
        double x1 = x * c1 - z * s1;
        double z1 = x * s1 + z * c1;
        double y1 = y * cp - z1 * sp;
        double z2 = y * sp + z1 * cp;
        double s = FOCAL / (FOCAL + z2 * 0.5);
        return new float[]{(float) (cx + x1 * u * s), (float) (cy + y1 * u * s), (float) z2};
    }

    private static float[] along(float cx, float cy, float u, double[] d, double r) {
        return project(cx, cy, u, d[0] * r, d[1] * r, d[2] * r);
    }

    enum Labels { NONE, FULL, NAMES }

    static void draw(Canvas c, float cx, float cy, float u, Laser[] lasers, boolean coreLive, Labels labels) {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < 8; i++) order.add(i);
        order.sort(Comparator.comparingDouble((Integer i) -> -along(cx, cy, u, dir(i), 1)[2]));
        for (int i : order) {
            Laser l = lasers[i];
            double[] d = dir(i);
            float[] tail = along(cx, cy, u, d, 0.15);
            float[] head = along(cx, cy, u, d, 1.05);
            if (l.lit && l.shown) Op.line(c, tail[0], tail[1], head[0], head[1], 3, Op.WATER);
            else Op.line(c, tail[0], tail[1], head[0], head[1], 1.6F, Op.DIM);
            emitter(c, cx, cy, u, d, l.tripped ? Op.AL : l.shown ? Op.LINE : Op.DIM);
        }
        float r = 0.2F * u;
        disc(c, cx, cy, r + 8.5F, Op.CORE);
        disc(c, cx, cy, r + 7.5F, Op.BG);
        disc(c, cx, cy, r + 1.25F, Op.LINE);
        disc(c, cx, cy, r - 1.25F, coreLive ? Op.CORE : Op.CORE_OFF);
        if (labels != Labels.NONE) labels(c, cx, cy, u, lasers, labels == Labels.NAMES);
    }

    private static void disc(Canvas c, float cx, float cy, float r, int col) {
        int steps = 40;
        for (int i = 0; i < steps; i++) {
            double a0 = Math.PI * 2 * i / steps;
            double a1 = Math.PI * 2 * (i + 1) / steps;
            c.tri(cx, cy, cx + (float) Math.cos(a0) * r, cy + (float) Math.sin(a0) * r,
                    cx + (float) Math.cos(a1) * r, cy + (float) Math.sin(a1) * r, col);
        }
    }

    private static void emitter(Canvas c, float cx, float cy, float u, double[] d, int col) {
        double[] up = {0, 1, 0.0001};
        double[] a = norm(cross(d, up));
        double[] b = norm(cross(d, a));
        double hw = 0.075;
        float[][] p = new float[8][];
        double[][] q = {{1.05, -1, -1}, {1.05, 1, -1}, {1.05, 1, 1}, {1.05, -1, 1},
                {1.4, -1, -1}, {1.4, 1, -1}, {1.4, 1, 1}, {1.4, -1, 1}};
        for (int k = 0; k < 8; k++) {
            double x = d[0] * q[k][0] + a[0] * q[k][1] * hw + b[0] * q[k][2] * hw;
            double y = d[1] * q[k][0] + a[1] * q[k][1] * hw + b[1] * q[k][2] * hw;
            double z = d[2] * q[k][0] + a[2] * q[k][1] * hw + b[2] * q[k][2] * hw;
            p[k] = project(cx, cy, u, x, y, z);
        }
        int[][] e = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] k : e) Op.line(c, p[k[0]][0], p[k[0]][1], p[k[1]][0], p[k[1]][1], 1.8F, col);
    }

    private static void labels(Canvas c, float cx, float cy, float u, Laser[] lasers, boolean names) {
        for (int i = 0; i < 8; i++) {
            double[] d = dir(i);
            float[] tip = along(cx, cy, u, d, 1.4);
            float dx = tip[0] - cx;
            boolean up = i % 2 == 0;
            boolean side = Math.abs(dx) > 0.5F * u;
            String name = "CBL-" + (i + 1);
            int col = lasers[i].tripped ? Op.AL : lasers[i].shown ? Op.TX : Op.DIM2;
            float gap = 0.075F * u + 9;
            float x = dx > 0 ? tip[0] + gap : tip[0] - gap;
            Op.A a = dx > 0 ? Op.A.START : Op.A.END;
            if (names) {
                if (side) Op.t(c, name, x, tip[1] + 6, 19, col, a);
                else Op.tc(c, name, tip[0] + (up ? -14 : 14), up ? tip[1] - gap : tip[1] + gap + 11, 19, col);
            } else if (side) {
                Op.t(c, name, x, tip[1] - 1, 23, col, a);
                Op.t(c, CODES[i], x, tip[1] + 19, 17, Op.DIM2, a);
            } else if (up) {
                Op.tc(c, name, tip[0], tip[1] - gap - 18, 23, col);
                Op.tc(c, CODES[i], tip[0], tip[1] - gap, 17, Op.DIM2);
            } else {
                Op.tc(c, name, tip[0], tip[1] + gap + 13, 23, col);
                Op.tc(c, CODES[i], tip[0], tip[1] + gap + 32, 17, Op.DIM2);
            }
        }
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] norm(double[] v) {
        double m = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new double[]{v[0] / m, v[1] / m, v[2] / m};
    }
}
