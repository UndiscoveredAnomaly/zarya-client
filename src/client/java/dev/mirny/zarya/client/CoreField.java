package dev.mirny.zarya.client;

final class CoreField {
    static final class Params {
        double cx, cy, cz, camX, camY, camZ;
        double time;
        float level;
        float ballRadius = CoreSettings.DEFAULT_RADIUS;
        float fieldRadius = CoreSettings.DEFAULT_FIELD_RADIUS;
        float fieldWidth = CoreSettings.DEFAULT_FIELD_WIDTH;
        int arrays;
        final double[] dishX = new double[ARRAYS];
        final double[] dishY = new double[ARRAYS];
        final double[] dishZ = new double[ARRAYS];
    }

    static final int ARRAYS = 4;
    static final int LOOPS = 12;
    static final int FEEDERS = 6;
    private static final int LOOP_POINTS = 72;
    private static final int FEEDER_POINTS = 18;
    static final float BASE = 0.30F;
    private static final double LINE_HALF = 0.05;
    private static final double LINE_HALF_PER_BLOCK = 0.0018;
    static final double BAND_SHARE = 0.62;
    private static final double CLEARANCE = 1.5;
    static final double HEIGHT_SHARE = 0.7;
    private static final double FLOW = 0.05;
    private static final int SWELLS = 2;

    private static final int MAX_QUADS = 2 * (LOOPS * LOOP_POINTS + ARRAYS * FEEDERS * FEEDER_POINTS);
    float[] xyz = new float[MAX_QUADS * 4 * 3];
    int[] argb = new int[MAX_QUADS * 4];
    int count;

    private final double[] lx = new double[LOOP_POINTS + 1];
    private final double[] ly = new double[LOOP_POINTS + 1];
    private final double[] lz = new double[LOOP_POINTS + 1];
    private final float[] lb = new float[LOOP_POINTS + 1];
    private final double[] fx = new double[FEEDER_POINTS + 1];
    private final double[] fy = new double[FEEDER_POINTS + 1];
    private final double[] fz = new double[FEEDER_POINTS + 1];
    private final float[] fb = new float[FEEDER_POINTS + 1];

    static double bandRadius(Params p) {
        if (p.fieldRadius > 0) return p.fieldRadius;
        if (p.arrays == 0) return Math.max(p.ballRadius + p.fieldWidth + CLEARANCE, 2 * p.ballRadius);
        double sum = 0;
        for (int i = 0; i < p.arrays; i++) sum += Math.hypot(p.dishX[i] - p.cx, p.dishZ[i] - p.cz);
        return Math.max(BAND_SHARE * sum / p.arrays, p.ballRadius + p.fieldWidth + CLEARANCE);
    }

    static double[] section(int k, int of) {
        double r = Math.sqrt((k + 0.5) / of);
        double a = k * 2.399963229728653;
        return new double[]{r * Math.cos(a), r * Math.sin(a)};
    }

    void build(Params p) {
        count = 0;
        vertexInQuad = 0;
        if (p.level <= 0.001F) return;
        double ring = bandRadius(p);
        double width = p.fieldWidth;
        double height = p.fieldWidth * HEIGHT_SHARE;
        for (int k = 0; k < LOOPS; k++) {
            double[] sec = section(k, LOOPS);
            double rho = ring + width * sec[0] + 0.25 * Math.sin(p.time * 0.3 + k * 1.7);
            double h = height * sec[1] + 0.2 * Math.sin(p.time * 0.23 + k * 2.3);
            for (int i = 0; i <= LOOP_POINTS; i++) {
                double theta = 2 * Math.PI * i / LOOP_POINTS;
                lx[i] = p.cx + rho * Math.cos(theta);
                ly[i] = p.cy + h;
                lz[i] = p.cz + rho * Math.sin(theta);
                double u = i / (double) LOOP_POINTS;
                lb[i] = brightness(SWELLS * u - FLOW * p.time + k * 0.137, p.level, 1F);
            }
            ribbon(p, lx, ly, lz, lb, LOOP_POINTS + 1);
        }
        for (int a = 0; a < p.arrays; a++) {
            double theta = Math.atan2(p.dishZ[a] - p.cz, p.dishX[a] - p.cx);
            double dish = Math.hypot(p.dishX[a] - p.cx, p.dishZ[a] - p.cz);
            double tx = -Math.sin(theta);
            double tz = Math.cos(theta);
            double ix = -Math.cos(theta);
            double iz = -Math.sin(theta);
            for (int f = 0; f < FEEDERS; f++) {
                double[] sec = section(f * (LOOPS / FEEDERS), LOOPS);
                double rho = ring + width * sec[0];
                double h = height * sec[1];
                double up = ((f % 3) - 1) * 0.9;
                double across = (f / 3 - 0.5) * 1.4;
                double sx = p.dishX[a] + tx * across;
                double sy = p.dishY[a] + up;
                double sz = p.dishZ[a] + tz * across;
                double ex = p.cx + rho * Math.cos(theta);
                double ey = p.cy + h;
                double ez = p.cz + rho * Math.sin(theta);
                double len = Math.max(1, Math.hypot(sx - ex, sz - ez));
                double c1x = sx + ix * 0.45 * len;
                double c1y = sy;
                double c1z = sz + iz * 0.45 * len;
                double c2x = ex - tx * 0.45 * len;
                double c2y = ey;
                double c2z = ez - tz * 0.45 * len;
                for (int i = 0; i <= FEEDER_POINTS; i++) {
                    double u = i / (double) FEEDER_POINTS;
                    double m = 1 - u;
                    double w0 = m * m * m;
                    double w1 = 3 * m * m * u;
                    double w2 = 3 * m * u * u;
                    double w3 = u * u * u;
                    fx[i] = w0 * sx + w1 * c1x + w2 * c2x + w3 * ex;
                    fy[i] = w0 * sy + w1 * c1y + w2 * c2y + w3 * ey;
                    fz[i] = w0 * sz + w1 * c1z + w2 * c2z + w3 * ez;
                    fb[i] = brightness(1.3 * u - 0.25 * p.time + f * 0.31 + a * 0.2, p.level, (float) Math.min(1, u / 0.12));
                }
                ribbon(p, fx, fy, fz, fb, FEEDER_POINTS + 1);
            }
        }
    }

    static float brightness(double turns, float level, float extra) {
        double wave = 0.5 + 0.5 * Math.sin(2 * Math.PI * turns);
        return (float) (BASE * (0.35 + 0.65 * wave * wave) * level * extra);
    }

    private void ribbon(Params p, double[] x, double[] y, double[] z, float[] bright, int n) {
        for (int i = 0; i < n - 1; i++) {
            if (count + 2 > MAX_QUADS) return;
            int a = i;
            int b = i + 1;
            double[] wa = side(p, x, y, z, a, n);
            double[] wb = side(p, x, y, z, b, n);
            float ba = bright[a];
            float bb = bright[b];
            quad(x[a] - wa[0], y[a] - wa[1], z[a] - wa[2], 0F, x[a], y[a], z[a], ba, x[b], y[b], z[b], bb, x[b] - wb[0], y[b] - wb[1], z[b] - wb[2], 0F);
            quad(x[a], y[a], z[a], ba, x[a] + wa[0], y[a] + wa[1], z[a] + wa[2], 0F, x[b] + wb[0], y[b] + wb[1], z[b] + wb[2], 0F, x[b], y[b], z[b], bb);
        }
    }

    private final double[] side = new double[3];

    private double[] side(Params p, double[] x, double[] y, double[] z, int i, int n) {
        int prev = Math.max(0, i - 1);
        int next = Math.min(n - 1, i + 1);
        double tx = x[next] - x[prev];
        double ty = y[next] - y[prev];
        double tz = z[next] - z[prev];
        double vx = p.camX - x[i];
        double vy = p.camY - y[i];
        double vz = p.camZ - z[i];
        double d = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double sx = ty * vz - tz * vy;
        double sy = tz * vx - tx * vz;
        double sz = tx * vy - ty * vx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        double half = LINE_HALF + LINE_HALF_PER_BLOCK * d;
        if (sl < 1e-9) {
            side[0] = side[1] = side[2] = 0;
        } else {
            side[0] = sx / sl * half;
            side[1] = sy / sl * half;
            side[2] = sz / sl * half;
        }
        return side;
    }

    private void quad(double x0, double y0, double z0, float k0, double x1, double y1, double z1, float k1,
                      double x2, double y2, double z2, float k2, double x3, double y3, double z3, float k3) {
        vertex(x0, y0, z0, k0);
        vertex(x1, y1, z1, k1);
        vertex(x2, y2, z2, k2);
        vertex(x3, y3, z3, k3);
        count++;
    }

    private void vertex(double x, double y, double z, float k) {
        int v = count * 4 + (vertexInQuad++ & 3);
        xyz[v * 3] = (float) x;
        xyz[v * 3 + 1] = (float) y;
        xyz[v * 3 + 2] = (float) z;
        argb[v] = CoreMesh.argb(null, CoreLook.RIM, k);
    }

    private int vertexInQuad;
}
