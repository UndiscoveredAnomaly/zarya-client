package dev.mirny.zarya.client;

final class CoreMotes {
    static final class Params {
        double cx, cy, cz, camX, camY, camZ;
        double time;
        float level;
        float ballRadius = CoreSettings.DEFAULT_RADIUS;
        int count = CoreSettings.DEFAULT_MOTES;
        float radius = CoreSettings.DEFAULT_MOTE_RADIUS;
        float bloom = 1F;
        float infall;
    }

    static final int MAX = 1000;
    static final int MAX_TOTAL = 1500;
    private static final double SIZE = 0.09;
    private static final double SIZE_PER_BLOCK = 0.0045;
    private static final float BRIGHT = 0.9F;
    private static final float GLOW = 0.55F;
    private static final double GLOW_SIZE = 0.7;
    private static final double NEAR_FULL = 4;
    private static final double NEAR_GONE = 1.5;
    private static final double INFALL_SECONDS = 20;
    private static final double INFALL_TURN = 3.2;
    private static final double INFALL_HIDES_BY = 0.02;

    float[] xyz = new float[MAX_TOTAL * 4 * 3];
    int[] argb = new int[MAX_TOTAL * 4];
    int count;
    float[] glowXyz = new float[MAX_TOTAL * 4 * 3];
    int[] glowArgb = new int[MAX_TOTAL * 4];
    int glowCount;

    void build(Params p) {
        count = 0;
        glowCount = 0;
        if (p.level <= 0.001F) return;
        int n = Math.min(p.count, MAX);
        for (int i = 0; i < n; i++) mote(p, i);
    }

    static double[] at(Params p, int i, double time) {
        double near = p.ballRadius + 1.5;
        double far = Math.max(near + 1, p.radius);
        double r = home(near, far, i);
        double y = 2 * CoreMesh.hash(i, 2) - 1;
        double phi = 2 * Math.PI * CoreMesh.hash(i, 3);
        double flat = Math.sqrt(1 - y * y);
        double hx = r * flat * Math.cos(phi);
        double hy = r * y * 0.8;
        double hz = r * flat * Math.sin(phi);

        double still = CoreSettings.DEFAULT_RADIUS + 1.5;
        double stillFar = Math.max(still + 1, p.radius);
        double swirl = 0.025 * (1.2 - Math.min(1, home(still, stillFar, i) / stillFar)) * time;
        double cs = Math.cos(swirl);
        double sn = Math.sin(swirl);
        double sx = hx * cs - hz * sn;
        double sz = hx * sn + hz * cs;
        double amp = 1.5 + 3 * CoreMesh.hash(i, 4);
        double w1 = 0.05 + 0.15 * CoreMesh.hash(i, 5);
        double w2 = 0.05 + 0.15 * CoreMesh.hash(i, 6);
        double w3 = 0.05 + 0.15 * CoreMesh.hash(i, 7);
        double x = p.cx + sx + amp * Math.sin(w1 * time + 6.28 * CoreMesh.hash(i, 8));
        double yy = p.cy + hy + 0.7 * amp * Math.sin(w2 * time + 6.28 * CoreMesh.hash(i, 9));
        double z = p.cz + sz + amp * Math.sin(w3 * time + 6.28 * CoreMesh.hash(i, 10));
        double twinkle = 0.55 + 0.45 * Math.sin((0.4 + 0.8 * CoreMesh.hash(i, 11)) * time + 6.28 * CoreMesh.hash(i, 12));
        double dx = x - p.cx;
        double dy = yy - p.cy;
        double dz = z - p.cz;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double edge = 1 - smooth(far * 0.75, far, dist);
        if (p.infall > 0F) {
            double s = time / INFALL_SECONDS + CoreMesh.hash(i, 14);
            s -= Math.floor(s);
            double keep = 1 - p.infall * s * s;
            double turn = INFALL_TURN * p.infall * s * s;
            double tc = Math.cos(turn);
            double ts = Math.sin(turn);
            x = p.cx + (dx * tc - dz * ts) * keep;
            z = p.cz + (dx * ts + dz * tc) * keep;
            yy = p.cy + dy * keep;
            edge *= 1 - smooth(0, INFALL_HIDES_BY, p.infall) * (1 - smooth(0, 0.1, s) * (1 - smooth(0.85, 1, s)));
        }
        return new double[]{x, yy, z, twinkle * edge};
    }

    private static double home(double near, double far, int i) {
        return Math.cbrt(near * near * near + (far * far * far - near * near * near) * CoreMesh.hash(i, 1));
    }

    private void mote(Params p, int i) {
        double[] m = at(p, i, p.time);
        sprite(p, m[0], m[1], m[2], m[3], i);
    }

    void addMote(Params p, double x, double y, double z, float brightness, int variant) {
        sprite(p, x, y, z, brightness, variant);
    }

    private void sprite(Params p, double x, double y, double z, double brightness, int variant) {
        if (count >= MAX_TOTAL || brightness <= 0.01) return;
        double[] m = {x, y, z};
        double vx = p.camX - x;
        double vy = p.camY - y;
        double vz = p.camZ - z;
        double d = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (d <= NEAR_GONE) return;
        float k = (float) (brightness * BRIGHT * p.level * smooth(NEAR_GONE, NEAR_FULL, d));
        if (k <= 0.005F) return;
        vx /= d;
        vy /= d;
        vz /= d;
        double rx = vz;
        double rz = -vx;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1e-6) {
            rx = 1;
            rz = 0;
        } else {
            rx /= rl;
            rz /= rl;
        }
        double ux = vy * rz;
        double uy = vz * rx - vx * rz;
        double uz = -vy * rx;
        double size = (SIZE + SIZE_PER_BLOCK * d) * (0.7 + 0.6 * CoreMesh.hash(variant, 13));
        double h = size / 2;
        corner(xyz, argb, count * 4, m, rx, 0, rz, ux, uy, uz, -h, -h, CoreMesh.argb(null, CoreLook.RIM, k));
        corner(xyz, argb, count * 4 + 1, m, rx, 0, rz, ux, uy, uz, h, -h, CoreMesh.argb(null, CoreLook.RIM, k));
        corner(xyz, argb, count * 4 + 2, m, rx, 0, rz, ux, uy, uz, h, h, CoreMesh.argb(null, CoreLook.RIM, k));
        corner(xyz, argb, count * 4 + 3, m, rx, 0, rz, ux, uy, uz, -h, h, CoreMesh.argb(null, CoreLook.RIM, k));
        count++;
        if (p.bloom > 0.001F) {
            double g = size * GLOW_SIZE / 2;
            int colour = CoreMesh.argb(null, CoreLook.RIM, k * GLOW * p.bloom);
            corner(glowXyz, glowArgb, glowCount * 4, m, rx, 0, rz, ux, uy, uz, -g, -g, colour);
            corner(glowXyz, glowArgb, glowCount * 4 + 1, m, rx, 0, rz, ux, uy, uz, g, -g, colour);
            corner(glowXyz, glowArgb, glowCount * 4 + 2, m, rx, 0, rz, ux, uy, uz, g, g, colour);
            corner(glowXyz, glowArgb, glowCount * 4 + 3, m, rx, 0, rz, ux, uy, uz, -g, g, colour);
            glowCount++;
        }
    }

    private static void corner(float[] xyz, int[] argb, int v, double[] m, double rx, double ry, double rz, double ux, double uy, double uz,
                               double a, double b, int colour) {
        xyz[v * 3] = (float) (m[0] + rx * a + ux * b);
        xyz[v * 3 + 1] = (float) (m[1] + ry * a + uy * b);
        xyz[v * 3 + 2] = (float) (m[2] + rz * a + uz * b);
        argb[v] = colour;
    }

    private static double smooth(double from, double to, double x) {
        double t = Math.max(0, Math.min(1, (x - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }
}
