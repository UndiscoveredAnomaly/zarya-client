package dev.mirny.zarya.client;

final class CoreRings {
    static final class Params {
        double cx, cy, cz;
        float ballRadius = CoreSettings.DEFAULT_RADIUS;
        double age;
        double window = Double.POSITIVE_INFINITY;
        float level;
        float bloom = 1F;
        float rate = CoreSettings.DEFAULT_RING_RATE;
        float speed = CoreSettings.DEFAULT_RING_SPEED;
    }

    static final float START_RADIUS = 2F;
    static final float END_RADIUS = 30F;
    static final float TRAVEL = 5F;
    static final float DEFAULT_SPEED = 2.25F;
    static final float DEFAULT_RATE = 8F;
    static final float WIDTH = 0.12F;
    static final float BLOOM = 0.9F;
    static final int SEGMENTS = 64;
    static final int MAX_PER_SIDE = 64;

    private static final int VERTICES_PER_RING = SEGMENTS * 2 * 4;
    private static final double[] COS = new double[SEGMENTS + 1];
    private static final double[] SIN = new double[SEGMENTS + 1];

    static {
        for (int j = 0; j <= SEGMENTS; j++) {
            double a = 2 * Math.PI * j / SEGMENTS;
            COS[j] = Math.cos(a);
            SIN[j] = Math.sin(a);
        }
    }

    float[] xyz = new float[2 * MAX_PER_SIDE * VERTICES_PER_RING * 3];
    int[] argb = new int[2 * MAX_PER_SIDE * VERTICES_PER_RING];
    int count;

    static double radiusAt(double out) {
        return START_RADIUS + (END_RADIUS - START_RADIUS) * out;
    }

    static final double FADE_IN = 0.2;

    static double brightnessAt(double s) {
        return Math.min(1, s / FADE_IN) * (1 - s);
    }

    static final double DIVE = 3;

    static double heightAt(double out) {
        return TRAVEL * (1 - Math.exp(-DIVE * out)) / (1 - Math.exp(-DIVE));
    }

    static double life(double speed) {
        return TRAVEL / speed;
    }

    void build(Params p) {
        count = 0;
        if (p.age < 0 || p.level <= 0 || p.bloom <= 0 || p.rate <= 0 || p.speed <= 0) return;
        double life = life(p.speed);
        double period = 1.0 / p.rate;
        long newest = (long) Math.floor(Math.min(p.age, p.window) / period);
        long oldest = Math.max(0, (long) Math.floor((p.age - life) / period) + 1);
        oldest = Math.max(oldest, newest - MAX_PER_SIDE + 1);
        for (long k = oldest; k <= newest; k++) {
            double s = (p.age - k * period) / life;
            if (s < 0 || s >= 1) continue;
            float bright = (float) (brightnessAt(s) * BLOOM * p.level * p.bloom);
            double out = 1 - s;
            double r = radiusAt(out);
            double away = heightAt(out);
            ring(p, r, p.cy + p.ballRadius + away, bright);
            ring(p, r, p.cy - p.ballRadius - away, bright);
        }
    }

    private void ring(Params p, double r, double y, float bright) {
        double inner = Math.max(0, r - WIDTH / 2);
        double outer = r + WIDTH / 2;
        int colour = CoreMesh.argb(null, CoreLook.RIM, bright);
        for (int j = 0; j < SEGMENTS; j++) {
            vertex(p, inner * COS[j], y, inner * SIN[j], colour);
            vertex(p, outer * COS[j], y, outer * SIN[j], colour);
            vertex(p, outer * COS[j + 1], y, outer * SIN[j + 1], colour);
            vertex(p, inner * COS[j + 1], y, inner * SIN[j + 1], colour);
        }
        for (int j = 0; j < SEGMENTS; j++) {
            vertex(p, r * COS[j], y - WIDTH / 2, r * SIN[j], colour);
            vertex(p, r * COS[j], y + WIDTH / 2, r * SIN[j], colour);
            vertex(p, r * COS[j + 1], y + WIDTH / 2, r * SIN[j + 1], colour);
            vertex(p, r * COS[j + 1], y - WIDTH / 2, r * SIN[j + 1], colour);
        }
    }

    private void vertex(Params p, double dx, double y, double dz, int colour) {
        if (count >= argb.length) return;
        xyz[count * 3] = (float) (p.cx + dx);
        xyz[count * 3 + 1] = (float) y;
        xyz[count * 3 + 2] = (float) (p.cz + dz);
        argb[count++] = colour;
    }
}
