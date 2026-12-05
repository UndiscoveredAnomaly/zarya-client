package dev.mirny.zarya.client;

final class Shockwave {
    record Spec(float radius, float duration, float ease, float opacity, float fade, float range, float volume, float pitch,
                ScreenShake.Spec shake) {
    }

    static final class Params {
        double cx, cy, cz, camX, camY, camZ;
        double radius;
        float brightness;
    }

    static final int LAT = 32;
    static final int LON = 64;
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

    private static final int MAX_VERTICES = 4 * LAT * LON;

    static final float START_OUTSIDE = 1.03F;

    float[] xyz = new float[MAX_VERTICES * 3];
    int[] argb = new int[MAX_VERTICES];
    int count;

    static double share(Spec spec, double age) {
        return Math.max(0, Math.min(1, age / spec.duration()));
    }

    static double radius(Spec spec, double ballRadius, double age) {
        double start = ballRadius * START_OUTSIDE;
        double t = share(spec, age);
        double swell = 1 - Math.pow(1 - t, spec.ease());
        return start + (Math.max(spec.radius(), start) - start) * swell;
    }

    static double brightness(Spec spec, double age) {
        double t = share(spec, age);
        return spec.opacity() * Math.pow(1 - t, spec.fade());
    }

    static boolean finished(Spec spec, double age) {
        return age >= spec.duration();
    }

    static double felt(Spec spec, double distance) {
        if (distance >= spec.range()) return 0;
        double d = Math.max(0, distance) / spec.range();
        return 1 - d * d;
    }

    void build(Params p) {
        count = 0;
        if (p.brightness <= 0 || p.radius <= 0) return;
        double dx = p.camX - p.cx;
        double dy = p.camY - p.cy;
        double dz = p.camZ - p.cz;
        boolean inside = Math.sqrt(dx * dx + dy * dy + dz * dz) < p.radius;
        int colour = CoreMesh.argb(null, CoreLook.RIM, p.brightness);
        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                int a = i * (LON + 1) + j;
                int b = a + 1;
                int c = b + LON + 1;
                int d = a + LON + 1;
                if (!inside && !(faces(p, a) || faces(p, b) || faces(p, c) || faces(p, d))) continue;
                vertex(p, a, colour);
                vertex(p, b, colour);
                vertex(p, c, colour);
                vertex(p, d, colour);
            }
        }
    }

    private static boolean faces(Params p, int g) {
        double vx = p.camX - (p.cx + p.radius * SPHERE_X[g]);
        double vy = p.camY - (p.cy + p.radius * SPHERE_Y[g]);
        double vz = p.camZ - (p.cz + p.radius * SPHERE_Z[g]);
        double dot = SPHERE_X[g] * vx + SPHERE_Y[g] * vy + SPHERE_Z[g] * vz;
        return dot > -0.02 * Math.sqrt(vx * vx + vy * vy + vz * vz);
    }

    private void vertex(Params p, int g, int colour) {
        xyz[count * 3] = (float) (p.cx + p.radius * SPHERE_X[g]);
        xyz[count * 3 + 1] = (float) (p.cy + p.radius * SPHERE_Y[g]);
        xyz[count * 3 + 2] = (float) (p.cz + p.radius * SPHERE_Z[g]);
        argb[count++] = colour;
    }
}
