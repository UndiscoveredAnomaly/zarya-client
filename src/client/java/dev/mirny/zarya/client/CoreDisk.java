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
        double shutter;
    }

    static final float INNER = 3F;

    static double innerFor(double chi) {
        return Kerr.isco(chi) / 2;
    }
    static final int RINGS = 24;
    static final int SEGMENTS = 128;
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

    static final double WOUND = 3;
    static final double LIFE = 8;
    static final double FRAME = 1.0 / 60;
    static final int[] AROUND = {5, 11, 23};
    static final double[] ACROSS = {1.1, 2.3, 4.7};
    static final double[] SHARE = {1, 0.7, 0.45};
    private static final int SEEDS = 4096;

    record Layer(double age, double weight, int seed) {
    }

    static Layer layer(double time, int which) {
        double cycle = time / LIFE + 0.5 * which;
        double lives = Math.floor(cycle);
        double lived = cycle - lives;
        return new Layer(WOUND + lived * LIFE, Math.sin(Math.PI * lived), (int) Math.floorMod((long) lives * 2 + which, (long) SEEDS));
    }

    static double cell(int a, int q, int around, int seed) {
        int h = Math.floorMod(a, around) * 374761393 + q * 668265263 + seed * (int) 2246822519L;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65535.0;
    }

    static double grain(double turn, double q, int around, int seed) {
        int a = (int) Math.floor(turn);
        int b = (int) Math.floor(q);
        double fa = turn - a;
        double fb = q - b;
        fa = fa * fa * (3 - 2 * fa);
        fb = fb * fb * (3 - 2 * fb);
        double near = cell(a, b, around, seed) * (1 - fa) + cell(a + 1, b, around, seed) * fa;
        double far = cell(a, b + 1, around, seed) * (1 - fa) + cell(a + 1, b + 1, around, seed) * fa;
        return (near * (1 - fb) + far * fb) * 2 - 1;
    }

    static double shear(double radius, double inner, double age) {
        return 1.5 * age * omega(radius, inner) / Math.max(radius, inner);
    }

    static double keep(double cells) {
        double t = Math.max(0, Math.min(1, (cells - 0.45) / 0.4));
        return 1 - t * t * (3 - 2 * t);
    }

    static double streak(double angle, double radius, double inner, double horizon, Layer[] layers, double shutter, double gap) {
        double omega = omega(radius, inner);
        double sum = 0;
        for (Layer layer : layers) {
            double turn = (angle - omega * layer.age) / (2 * Math.PI);
            double change = Math.max(shear(radius, inner, layer.age) * gap, omega * shutter) / (2 * Math.PI);
            for (int octave = 0; octave < AROUND.length; octave++) {
                int around = AROUND[octave];
                double across = ACROSS[octave] / horizon;
                double keep = keep(Math.max(change * around, gap * across));
                if (keep > 0) sum += layer.weight * SHARE[octave] * keep * grain(turn * around, radius * across, around, layer.seed + around);
            }
        }
        return 0.6 + 0.4 * Math.max(-1.3, Math.min(1.3, 1.25 * sum));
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
        Layer[] layers = {layer(p.time, 0), layer(p.time, 1)};
        for (int k = 0; k < RINGS; k++) {
            double r0 = radiusAt(p, k);
            double r1 = radiusAt(p, k + 1);
            double g0 = r1 - r0;
            double g1 = k + 2 <= RINGS ? radiusAt(p, k + 2) - r1 : g0;
            for (int j = 0; j < SEGMENTS; j++) {
                vertex(p, r0, j, inner, ex, ez, layers, g0);
                vertex(p, r1, j, inner, ex, ez, layers, g1);
                vertex(p, r1, j + 1, inner, ex, ez, layers, g1);
                vertex(p, r0, j + 1, inner, ex, ez, layers, g0);
            }
        }
    }

    private void vertex(Params p, double r, int j, double inner, double ex, double ez, Layer[] layers, double gap) {
        double dx = r * COS[j];
        double dz = r * SIN[j];
        double x = (r - inner) / (p.outer - inner);
        double angle = 2 * Math.PI * j / SEGMENTS;
        double beam = 1 + 0.45 * Math.cos(angle - 1.1);
        float bright = (float) (falloff(x) * streak(angle, r, inner, p.ballRadius, layers, p.shutter, gap) * beam * BLOOM * p.level * p.bloom);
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
