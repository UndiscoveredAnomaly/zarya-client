package dev.mirny.zarya.client;

final class CoreDisk {
    static final class Params {
        double cx, cy, cz, camX, camY, camZ;
        float ballRadius = 1F;
        float outer;
        float level;
        float bloom = 1F;
        float spin;
        double time;
    }

    static final float INNER = 3F;

    static double innerFor(double chi) {
        return Kerr.isco(chi) / 2;
    }
    static final int RINGS = 24;
    static final int SEGMENTS = 128;
    static final int ARMS = 3;
    static final double WIND = 7;
    static final double SPIN = 2.4;
    static final float BLOOM = 0.45F;
    static final double SEAM = 0.75;
    static final float[] HOT = {1F, 0.97F, 0.9F};

    private static final double[] COS = new double[SEGMENTS + 1];
    private static final double[] SIN = new double[SEGMENTS + 1];

    static {
        for (int j = 0; j <= SEGMENTS; j++) {
            double a = 2 * Math.PI * j / SEGMENTS;
            COS[j] = Math.cos(a);
            SIN[j] = Math.sin(a);
        }
    }

    float[] xyz = new float[RINGS * SEGMENTS * 4 * 3];
    int[] argbBack = new int[RINGS * SEGMENTS * 4];
    int[] argbFront = new int[RINGS * SEGMENTS * 4];
    int count;

    static double radiusAt(Params p, int k) {
        double inner = p.ballRadius * innerFor(p.spin);
        double x = (double) k / RINGS;
        return inner + (p.outer - inner) * x * x;
    }

    static double falloff(double x) {
        return Math.min(1, x / 0.04 + 0.35) * Math.pow(1 - x, 1.6);
    }

    static double streak(double angle, double x, double radius, double inner, double time) {
        double omega = SPIN * Math.pow(inner / Math.max(radius, inner), 1.5);
        double phase = ARMS * (angle - omega * time) + WIND * x;
        return 0.6 + 0.4 * Math.sin(phase);
    }

    static final double BAND_FROM = 2.8;
    static final double BAND_TO = 4.5;

    static double bandLimit(double change) {
        double t = Math.max(0, Math.min(1, (change - BAND_FROM) / (BAND_TO - BAND_FROM)));
        return 1 - t * t * (3 - 2 * t);
    }

    static double radialPhaseGradient(double radius, double inner, double outer, double time) {
        double r = Math.max(radius, inner);
        return -ARMS * time * (-1.5 * omega(radius, inner) / r) + WIND / (outer - inner);
    }

    static double omega(double radius, double inner) {
        return SPIN * Math.pow(inner / Math.max(radius, inner), 1.5);
    }

    static double frontShare(double along) {
        double t = Math.max(0, Math.min(1, 0.5 + along / (2 * SEAM)));
        return t * t * (3 - 2 * t);
    }

    void build(Params p) {
        count = 0;
        double inner = p.ballRadius * innerFor(p.spin);
        if (p.level <= 0.001F || p.bloom <= 0.001F || p.outer <= inner + 0.2) return;
        double ex = p.camX - p.cx;
        double ez = p.camZ - p.cz;
        double el = Math.sqrt(ex * ex + ez * ez);
        if (el > 1e-6) {
            ex /= el;
            ez /= el;
        } else {
            ex = 0;
            ez = 0;
        }
        for (int k = 0; k < RINGS; k++) {
            double r0 = radiusAt(p, k);
            double r1 = radiusAt(p, k + 1);
            for (int j = 0; j < SEGMENTS; j++) {
                vertex(p, r0, j, inner, ex, ez);
                vertex(p, r1, j, inner, ex, ez);
                vertex(p, r1, j + 1, inner, ex, ez);
                vertex(p, r0, j + 1, inner, ex, ez);
            }
        }
    }

    private void vertex(Params p, double r, int j, double inner, double ex, double ez) {
        double dx = r * COS[j];
        double dz = r * SIN[j];
        double x = (r - inner) / (p.outer - inner);
        double angle = 2 * Math.PI * j / SEGMENTS;
        double beam = 1 + 0.45 * Math.cos(angle - 1.1);
        float bright = (float) (falloff(x) * streak(angle, x, r, inner, p.time) * beam * BLOOM * p.level * p.bloom);
        float mix = (float) Math.min(1, x * 1.6);
        float[] rgb = {HOT[0] + (CoreLook.RIM[0] - HOT[0]) * mix, HOT[1] + (CoreLook.RIM[1] - HOT[1]) * mix, HOT[2] + (CoreLook.RIM[2] - HOT[2]) * mix};
        double front = frontShare(dx * ex + dz * ez);
        int i = count++;
        xyz[i * 3] = (float) (p.cx + dx);
        xyz[i * 3 + 1] = (float) p.cy;
        xyz[i * 3 + 2] = (float) (p.cz + dz);
        argbBack[i] = CoreMesh.argb(null, rgb, (float) (bright * (1 - front)));
        argbFront[i] = CoreMesh.argb(null, rgb, (float) (bright * front));
    }
}
