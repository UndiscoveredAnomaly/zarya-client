package dev.mirny.zarya.client;

import java.util.Random;

final class CoreEjecta {
    interface World {
        boolean solid(double x, double y, double z);
    }

    static final int MAX = 400;
    static final double TICK = 0.05;
    static final double SPEED_MIN = 7;
    static final double SPEED_MAX = 16;
    static final double LIFE_MIN = 4;
    static final double LIFE_MAX = 8;
    static final double RESTITUTION = 1.0;
    static final double SCUFF = 1.0;
    static final double FADE_IN = 0.1;
    static final double FADE_OUT = 1.0;
    private static final int MAX_STEPS = 4;
    private static final int GAP = 40;
    private static final int SUBSTEPS = 2;

    final double[] x = new double[MAX];
    final double[] y = new double[MAX];
    final double[] z = new double[MAX];
    final double[] prevX = new double[MAX];
    final double[] prevY = new double[MAX];
    final double[] prevZ = new double[MAX];
    final double[] vx = new double[MAX];
    final double[] vy = new double[MAX];
    final double[] vz = new double[MAX];
    final double[] age = new double[MAX];
    final double[] life = new double[MAX];
    int count;

    private final Random random;
    private double carry;
    private long lastTick = Long.MIN_VALUE;

    CoreEjecta() {
        this(new Random());
    }

    CoreEjecta(Random random) {
        this.random = random;
    }

    void update(long tick, double cx, double cy, double cz, double radius, float perSecond, World world) {
        if (lastTick == Long.MIN_VALUE || tick < lastTick || tick - lastTick > GAP) {
            count = 0;
            carry = 0;
            lastTick = tick;
            return;
        }
        long behind = tick - lastTick;
        lastTick = tick;
        for (long i = Math.max(0, behind - MAX_STEPS); i < behind; i++) step(cx, cy, cz, radius, perSecond, world);
    }

    private void step(double cx, double cy, double cz, double radius, float perSecond, World world) {
        for (int i = 0; i < count; i++) {
            prevX[i] = x[i];
            prevY[i] = y[i];
            prevZ[i] = z[i];
            age[i] += TICK;
            for (int s = 0; s < SUBSTEPS; s++) move(i, TICK / SUBSTEPS, world);
            double dx = x[i] - cx;
            double dy = y[i] - cy;
            double dz = z[i] - cz;
            if (age[i] >= life[i] || dx * dx + dy * dy + dz * dz < radius * radius) {
                remove(i);
                i--;
            }
        }
        carry += perSecond * TICK;
        while (carry >= 1) {
            carry -= 1;
            if (count < MAX) spawn(cx, cy, cz, radius);
        }
    }

    private void move(int i, double dt, World world) {
        double nx = x[i] + vx[i] * dt;
        if (world.solid(nx, y[i], z[i])) {
            vx[i] = -vx[i] * RESTITUTION;
            vy[i] *= SCUFF;
            vz[i] *= SCUFF;
        } else {
            x[i] = nx;
        }
        double ny = y[i] + vy[i] * dt;
        if (world.solid(x[i], ny, z[i])) {
            vy[i] = -vy[i] * RESTITUTION;
            vx[i] *= SCUFF;
            vz[i] *= SCUFF;
        } else {
            y[i] = ny;
        }
        double nz = z[i] + vz[i] * dt;
        if (world.solid(x[i], y[i], nz)) {
            vz[i] = -vz[i] * RESTITUTION;
            vx[i] *= SCUFF;
            vy[i] *= SCUFF;
        } else {
            z[i] = nz;
        }
    }

    private void spawn(double cx, double cy, double cz, double radius) {
        double dy = 2 * random.nextDouble() - 1;
        double phi = 2 * Math.PI * random.nextDouble();
        double flat = Math.sqrt(1 - dy * dy);
        double dx = flat * Math.cos(phi);
        double dz = flat * Math.sin(phi);
        double speed = SPEED_MIN + (SPEED_MAX - SPEED_MIN) * random.nextDouble();
        int i = count++;
        x[i] = prevX[i] = cx + dx * radius * 1.02;
        y[i] = prevY[i] = cy + dy * radius * 1.02;
        z[i] = prevZ[i] = cz + dz * radius * 1.02;
        vx[i] = dx * speed;
        vy[i] = dy * speed;
        vz[i] = dz * speed;
        age[i] = 0;
        life[i] = LIFE_MIN + (LIFE_MAX - LIFE_MIN) * random.nextDouble();
    }

    private void remove(int i) {
        int last = --count;
        if (i == last) return;
        x[i] = x[last];
        y[i] = y[last];
        z[i] = z[last];
        prevX[i] = prevX[last];
        prevY[i] = prevY[last];
        prevZ[i] = prevZ[last];
        vx[i] = vx[last];
        vy[i] = vy[last];
        vz[i] = vz[last];
        age[i] = age[last];
        life[i] = life[last];
    }

    double brightness(int i) {
        return Math.min(1, age[i] / FADE_IN) * Math.min(1, Math.max(0, (life[i] - age[i]) / FADE_OUT));
    }

    void build(CoreMotes sink, CoreMotes.Params p, float partial, double ox, double oy, double oz) {
        for (int i = 0; i < count; i++) {
            double px = prevX[i] + (x[i] - prevX[i]) * partial;
            double py = prevY[i] + (y[i] - prevY[i]) * partial;
            double pz = prevZ[i] + (z[i] - prevZ[i]) * partial;
            sink.addMote(p, px - ox, py - oy, pz - oz, (float) brightness(i), i);
        }
    }
}
