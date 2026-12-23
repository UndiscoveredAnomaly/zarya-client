package dev.mirny.zarya.client;

public final class CblBeam {
    public static final int STEPS = 14;
    private static final double S = Math.sqrt(0.5);
    public static final int PLANES = 3;
    private static final double MODEL_REACH = 8;

    public static final double[][] LAYERS = {
            {70, 150, 0.16},
            {36, 90, 0.40},
            {14, 34, 1.00},
    };

    private CblBeam() {
    }

    public static double reach(double scale) {
        double ring = ringRadius(1, 1) + RING_WIDTH / 2;
        double ribbon = Math.max(LAYERS[0][0], LAYERS[0][1]) / 2;
        return Math.max(ring, ribbon) * scale / 16;
    }

    public static double[] bounds(int stepX, int stepZ, boolean above, double scale) {
        double margin = Math.max(MODEL_REACH, reach(scale) + 1);
        double[] to = {stepX * STEPS, above ? -STEPS : STEPS, stepZ * STEPS};
        double[] out = new double[6];
        for (int axis = 0; axis < 3; axis++) {
            out[axis] = Math.min(0, to[axis]) - margin;
            out[axis + 3] = Math.max(0, to[axis]) + 1 + margin;
        }
        return out;
    }

    public static double[] lens(boolean above) {
        return new double[]{24, above ? 24 : 104, 24};
    }

    public static double[] direction(boolean above) {
        return new double[]{0, above ? -S : S, -S};
    }

    public static double length() {
        return STEPS * 16 * Math.sqrt(2);
    }

    public static double[] end(boolean above) {
        double[] p = lens(above);
        double[] d = direction(above);
        double len = length();
        return new double[]{p[0] + d[0] * len, p[1] + d[1] * len, p[2] + d[2] * len};
    }

    public static float[] ribbons(boolean above, double width0, double width1) {
        return ribbons(above, width0, width1, 0, 1);
    }

    public static float[] ribbons(boolean above, double w0, double w1, double from, double to) {
        double[] lens = lens(above);
        double[] d = direction(above);
        double full = length();
        double[] p0 = {lens[0] + d[0] * full * from, lens[1] + d[1] * full * from, lens[2] + d[2] * full * from};
        double len = full * (to - from);
        double width0 = w0 + (w1 - w0) * from;
        double width1 = w0 + (w1 - w0) * to;
        double[] e1 = {1, 0, 0};
        double[] e2 = {d[1] * e1[2] - d[2] * e1[1], d[2] * e1[0] - d[0] * e1[2], d[0] * e1[1] - d[1] * e1[0]};
        float[] out = new float[PLANES * PanelModel.QUAD];
        for (int p = 0; p < PLANES; p++) {
            double a = Math.PI * p / PLANES;
            double[] s = {Math.cos(a) * e1[0] + Math.sin(a) * e2[0], Math.cos(a) * e1[1] + Math.sin(a) * e2[1],
                    Math.cos(a) * e1[2] + Math.sin(a) * e2[2]};
            double[] n = {s[1] * d[2] - s[2] * d[1], s[2] * d[0] - s[0] * d[2], s[0] * d[1] - s[1] * d[0]};
            int at = p * PanelModel.QUAD;
            double[][] corners = {
                    {p0[0] - s[0] * width0 / 2, p0[1] - s[1] * width0 / 2, p0[2] - s[2] * width0 / 2},
                    {p0[0] + s[0] * width0 / 2, p0[1] + s[1] * width0 / 2, p0[2] + s[2] * width0 / 2},
                    {p0[0] + d[0] * len + s[0] * width1 / 2, p0[1] + d[1] * len + s[1] * width1 / 2, p0[2] + d[2] * len + s[2] * width1 / 2},
                    {p0[0] + d[0] * len - s[0] * width1 / 2, p0[1] + d[1] * len - s[1] * width1 / 2, p0[2] + d[2] * len - s[2] * width1 / 2}};
            double[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            for (int v = 0; v < 4; v++) {
                out[at + v * 5] = (float) corners[v][0];
                out[at + v * 5 + 1] = (float) corners[v][1];
                out[at + v * 5 + 2] = (float) corners[v][2];
                out[at + v * 5 + 3] = (float) uv[v][0];
                out[at + v * 5 + 4] = (float) uv[v][1];
            }
            out[at + 20] = (float) n[0];
            out[at + 21] = (float) n[1];
            out[at + 22] = (float) n[2];
        }
        return out;
    }

    public static final int RING_SEGMENTS = 32;
    public static final double RING_FROM = 1.3;
    public static final double RING_TO = 1.9;
    public static final double RING_WIDTH = 7;

    public static double halfWidth(int layer, double f) {
        return (LAYERS[layer][0] + (LAYERS[layer][1] - LAYERS[layer][0]) * f) / 2;
    }

    public static double ringRadius(double f, double u) {
        double near = halfWidth(2, f) * RING_FROM;
        double far = halfWidth(0, f) * RING_TO;
        double e = 1 - (1 - u) * (1 - u);
        return near + (far - near) * e;
    }

    public static double ringAlpha(double u) {
        return Math.pow(1 - Math.max(0, Math.min(1, u)), 1.3);
    }

    public static float[] ring(boolean above, double f, double radius, double width) {
        double[] lens = lens(above);
        double[] d = direction(above);
        double len = length();
        double[] c = {lens[0] + d[0] * len * f, lens[1] + d[1] * len * f, lens[2] + d[2] * len * f};
        double[] e1 = {1, 0, 0};
        double[] e2 = {d[1] * e1[2] - d[2] * e1[1], d[2] * e1[0] - d[0] * e1[2], d[0] * e1[1] - d[1] * e1[0]};
        double r0 = Math.max(0.01, radius - width / 2);
        double r1 = radius + width / 2;
        float[] out = new float[RING_SEGMENTS * PanelModel.QUAD];
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double a0 = 2 * Math.PI * i / RING_SEGMENTS;
            double a1 = 2 * Math.PI * (i + 1) / RING_SEGMENTS;
            double[][] corners = {at(c, e1, e2, r0, a0), at(c, e1, e2, r1, a0), at(c, e1, e2, r1, a1), at(c, e1, e2, r0, a1)};
            double[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            int base = i * PanelModel.QUAD;
            for (int v = 0; v < 4; v++) {
                out[base + v * 5] = (float) corners[v][0];
                out[base + v * 5 + 1] = (float) corners[v][1];
                out[base + v * 5 + 2] = (float) corners[v][2];
                out[base + v * 5 + 3] = (float) uv[v][0];
                out[base + v * 5 + 4] = (float) uv[v][1];
            }
            out[base + 20] = (float) d[0];
            out[base + 21] = (float) d[1];
            out[base + 22] = (float) d[2];
        }
        return out;
    }

    private static double[] at(double[] c, double[] e1, double[] e2, double r, double a) {
        double cs = Math.cos(a) * r;
        double sn = Math.sin(a) * r;
        return new double[]{c[0] + e1[0] * cs + e2[0] * sn, c[1] + e1[1] * cs + e2[1] * sn, c[2] + e1[2] * cs + e2[2] * sn};
    }
}
