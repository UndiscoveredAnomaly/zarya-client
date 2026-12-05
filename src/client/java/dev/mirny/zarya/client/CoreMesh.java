package dev.mirny.zarya.client;

final class CoreMesh {
    static final class Params {
        double cx, cy, cz, camX, camY, camZ;
        double time;
        double phase;
        float level;
        float radius = CoreSettings.DEFAULT_RADIUS;
        float rim = CoreSettings.DEFAULT_RIM;
        float bloom = 1F;
        CoreLook look = CoreLook.OFF;
        boolean horizon;
    }

    static final int LAT = 24;
    static final int LON = 48;
    private static final int FLARE_PARTS = 6;

    static final float[] BODY_DARK = {0.012F, 0.018F, 0.035F};
    private static final float BODY_RIM = 0.55F;
    private static final float MIDDLE = 0.04F;
    private static final float GLOW_SPHERE = 1.01F;
    private static final float FLARE_BLOOM = 0.9F;
    private static final double FLARE_LIFE = 2.0;

    static int bodyAlpha(float level) {
        return Math.round(255 * Math.max(0.12F, Math.min(1F, level)));
    }

    private static final int GRID = (LAT + 1) * (LON + 1);
    private static final float[] SPHERE_X = new float[GRID];
    private static final float[] SPHERE_Y = new float[GRID];
    private static final float[] SPHERE_Z = new float[GRID];

    static {
        for (int i = 0; i <= LAT; i++) {
            double theta = Math.PI * i / LAT;
            for (int j = 0; j <= LON; j++) {
                double phi = 2 * Math.PI * j / LON;
                int g = i * (LON + 1) + j;
                SPHERE_X[g] = (float) (Math.sin(theta) * Math.cos(phi));
                SPHERE_Y[g] = (float) Math.cos(theta);
                SPHERE_Z[g] = (float) (Math.sin(theta) * Math.sin(phi));
            }
        }
    }

    private static final int MAX_VERTICES = 4 * (LAT * LON + 64);

    float[] bodyXyz = new float[MAX_VERTICES * 3];
    int[] bodyArgb = new int[MAX_VERTICES];
    int bodyCount;
    float[] glowXyz = new float[MAX_VERTICES * 3];
    int[] glowArgb = new int[MAX_VERTICES];
    int glowCount;

    private final float[] dots = new float[GRID];
    private final float[] bodyK = new float[GRID];
    private final float[] glowK = new float[GRID];

    void build(Params p) {
        bodyCount = 0;
        glowCount = 0;
        if (p.horizon) {
            blackBall(p);
            return;
        }
        sphere(p);
        flares(p);
    }

    private void sphere(Params p) {
        double dx = p.camX - p.cx;
        double dy = p.camY - p.cy;
        double dz = p.camZ - p.cz;
        if (Math.sqrt(dx * dx + dy * dy + dz * dz) <= p.radius * GLOW_SPHERE) return;
        float amp = p.look.amplitude();
        for (int g = 0; g < GRID; g++) {
            float nx = SPHERE_X[g];
            float ny = SPHERE_Y[g];
            float nz = SPHERE_Z[g];
            double vx = p.camX - (p.cx + p.radius * nx);
            double vy = p.camY - (p.cy + p.radius * ny);
            double vz = p.camZ - (p.cz + p.radius * nz);
            double facing = (nx * vx + ny * vy + nz * vz) / Math.sqrt(vx * vx + vy * vy + vz * vz);
            dots[g] = (float) facing;
            double rim = Math.pow(1 - Math.max(0, Math.min(1, facing)), p.rim);
            double waver = Math.max(0, 1 + amp * shimmer(nx, ny, nz, p.phase));
            bodyK[g] = (float) (rim * waver * p.level * BODY_RIM);
            glowK[g] = (float) ((MIDDLE + (1 - MIDDLE) * rim) * waver * p.level * p.bloom);
        }
        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                int a = i * (LON + 1) + j;
                int b = a + 1;
                int c = b + LON + 1;
                int d = a + LON + 1;
                if (Math.max(Math.max(dots[a], dots[b]), Math.max(dots[c], dots[d])) <= -0.02F) continue;
                sphereVertex(p, a);
                sphereVertex(p, b);
                sphereVertex(p, c);
                sphereVertex(p, d);
            }
        }
    }

    private void blackBall(Params p) {
        double dx = p.camX - p.cx;
        double dy = p.camY - p.cy;
        double dz = p.camZ - p.cz;
        if (Math.sqrt(dx * dx + dy * dy + dz * dz) <= p.radius * GLOW_SPHERE) return;
        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                int a = i * (LON + 1) + j;
                int[] corner = {a, a + 1, a + 1 + LON + 1, a + LON + 1};
                for (int g : corner) {
                    body((float) (p.cx + p.radius * SPHERE_X[g]), (float) (p.cy + p.radius * SPHERE_Y[g]), (float) (p.cz + p.radius * SPHERE_Z[g]), BLACK);
                }
            }
        }
    }

    private static final int BLACK = 0xFF000000;

    private void sphereVertex(Params p, int g) {
        float nx = SPHERE_X[g];
        float ny = SPHERE_Y[g];
        float nz = SPHERE_Z[g];
        body((float) (p.cx + p.radius * nx), (float) (p.cy + p.radius * ny), (float) (p.cz + p.radius * nz), argb(BODY_DARK, CoreLook.RIM, bodyK[g]));
        float r = p.radius * GLOW_SPHERE;
        glow((float) (p.cx + r * nx), (float) (p.cy + r * ny), (float) (p.cz + r * nz), argb(null, CoreLook.RIM, glowK[g]));
    }

    static double shimmer(double x, double y, double z, double t) {
        return 0.5 * Math.sin(3.1 * x + 1.7 * y + t * 2.1)
                + 0.3 * Math.sin(4.7 * z - 2.9 * x + t * 3.3 + 1.3)
                + 0.2 * Math.sin(6.3 * y + 3.7 * z - t * 4.1 + 2.7);
    }

    private void flares(Params p) {
        float level = p.look.flareLevel();
        if (level <= 0 || p.level <= 0) return;
        double wx = p.camX - p.cx;
        double wy = p.camY - p.cy;
        double wz = p.camZ - p.cz;
        double d = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (d <= p.radius * 1.3) return;
        wx /= d;
        wy /= d;
        wz /= d;
        double rx = wz;
        double ry = 0;
        double rz = -wx;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1e-6) {
            rx = 1;
            rz = 0;
        } else {
            rx /= rl;
            rz /= rl;
        }
        double ux = wy * rz - wz * ry;
        double uy = wz * rx - wx * rz;
        double uz = wx * ry - wy * rx;
        double silhouette = p.radius / Math.sqrt(1 - (p.radius / d) * (p.radius / d));
        double life = FLARE_LIFE;
        for (int k = 0; k < CoreLook.FLARES; k++) {
            double strength = Math.max(0, Math.min(1, level - k));
            if (strength <= 0) continue;
            double t = p.time + hash(k, 0) * life;
            long round = (long) Math.floor(t / life);
            double x = t / life - round;
            double phi = 2 * Math.PI * hash(k, (int) round + 1);
            double bend = (hash(k, (int) round + 7) - 0.5) * 1.2;
            double reach = p.look.flareReach() * p.radius * strength * Math.pow(Math.sin(Math.PI * x), 0.8);
            if (reach < 0.02 * p.radius) continue;
            double width = 0.14 * p.radius * strength;
            double dx = Math.cos(phi) * rx + Math.sin(phi) * ux;
            double dy = Math.cos(phi) * ry + Math.sin(phi) * uy;
            double dz = Math.cos(phi) * rz + Math.sin(phi) * uz;
            double sx = -Math.sin(phi) * rx + Math.cos(phi) * ux;
            double sy = -Math.sin(phi) * ry + Math.cos(phi) * uy;
            double sz = -Math.sin(phi) * rz + Math.cos(phi) * uz;
            double base = silhouette * 0.97;
            for (int m = 0; m < FLARE_PARTS; m++) {
                double q0 = m / (double) FLARE_PARTS;
                double q1 = (m + 1) / (double) FLARE_PARTS;
                for (int corner = 0; corner < 4; corner++) {
                    double q = corner < 2 ? q0 : q1;
                    double side = corner == 0 || corner == 3 ? -1 : 1;
                    double half = 0.5 * width * Math.pow(1 - q, 0.9);
                    double along = base + reach * q;
                    double across = bend * reach * q * q * 0.5 + side * half;
                    float k2 = (float) (Math.pow(1 - q, 1.3) * FLARE_BLOOM * p.level * p.bloom);
                    glow((float) (p.cx + dx * along + sx * across), (float) (p.cy + dy * along + sy * across),
                            (float) (p.cz + dz * along + sz * across), argb(null, CoreLook.RIM, k2));
                }
            }
        }
    }

    static double hash(int a, int b) {
        long h = a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    private void body(float x, float y, float z, int argb) {
        if (bodyCount >= MAX_VERTICES) return;
        bodyXyz[bodyCount * 3] = x;
        bodyXyz[bodyCount * 3 + 1] = y;
        bodyXyz[bodyCount * 3 + 2] = z;
        bodyArgb[bodyCount++] = argb;
    }

    private void glow(float x, float y, float z, int argb) {
        if (glowCount >= MAX_VERTICES) return;
        glowXyz[glowCount * 3] = x;
        glowXyz[glowCount * 3 + 1] = y;
        glowXyz[glowCount * 3 + 2] = z;
        glowArgb[glowCount++] = argb;
    }

    static int argb(float[] base, float[] rgb, float k) {
        int r = channel((base == null ? 0 : base[0]) + rgb[0] * k);
        int g = channel((base == null ? 0 : base[1]) + rgb[1] * k);
        int b = channel((base == null ? 0 : base[2]) + rgb[2] * k);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static int channel(float c) {
        return Math.max(0, Math.min(255, Math.round(c * 255)));
    }
}
