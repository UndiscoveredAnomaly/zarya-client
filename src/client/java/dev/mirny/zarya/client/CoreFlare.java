package dev.mirny.zarya.client;

final class CoreFlare {
    static final double STAR_HALF = 4.0;
    static final double STREAK_HALF = 7.0;
    static final double STREAK_ASPECT = 178.0 / 320.0;
    static final float BASE = 0.6F;
    static final double FULL_DISTANCE = 32;
    static final double FADE_TO = 42;
    static final double BLAZE_GROWTH = 0.1;

    final float[] xyz = new float[12];

    boolean build(double cx, double cy, double cz, double camX, double camY, double camZ, double halfW, double halfH) {
        double ex = camX - cx;
        double ey = camY - cy;
        double ez = camZ - cz;
        double len = Math.sqrt(ex * ex + ey * ey + ez * ez);
        if (len < 1e-6) return false;
        ex /= len;
        ey /= len;
        ez /= len;
        double rx = ez;
        double ry = 0;
        double rz = -ex;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1e-6) {
            rx = 1;
            rz = 0;
        } else {
            rx /= rl;
            rz /= rl;
        }
        double ux = ey * rz - ez * ry;
        double uy = ez * rx - ex * rz;
        double uz = ex * ry - ey * rx;
        corner(0, cx, cy, cz, -rx * halfW + ux * halfH, -ry * halfW + uy * halfH, -rz * halfW + uz * halfH);
        corner(1, cx, cy, cz, rx * halfW + ux * halfH, ry * halfW + uy * halfH, rz * halfW + uz * halfH);
        corner(2, cx, cy, cz, rx * halfW - ux * halfH, ry * halfW - uy * halfH, rz * halfW - uz * halfH);
        corner(3, cx, cy, cz, -rx * halfW - ux * halfH, -ry * halfW - uy * halfH, -rz * halfW - uz * halfH);
        return true;
    }

    private void corner(int i, double cx, double cy, double cz, double dx, double dy, double dz) {
        xyz[i * 3] = (float) (cx + dx);
        xyz[i * 3 + 1] = (float) (cy + dy);
        xyz[i * 3 + 2] = (float) (cz + dz);
    }

    static double flareFalloff(double distance) {
        if (distance >= FADE_TO) return 0;
        if (distance <= FULL_DISTANCE) return 1;
        return (FADE_TO - distance) / (FADE_TO - FULL_DISTANCE);
    }

    static float strength(float level, float bright, double distance, float setting) {
        double s = level * Math.min(1.0, BASE * Math.max(1F, bright)) * flareFalloff(distance) * setting;
        return (float) Math.max(0, Math.min(1, s));
    }

    static int passes(float bright) {
        return Math.max(1, Math.round(bright));
    }

    static double growth(float bright) {
        return 1 + BLAZE_GROWTH * Math.max(0F, bright - 1F);
    }

    static int argb(float strength) {
        int c = Math.round(255 * Math.max(0F, Math.min(1F, strength)));
        return 0xFF000000 | c << 16 | c << 8 | c;
    }
}
