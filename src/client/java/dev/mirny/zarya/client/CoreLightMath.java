package dev.mirny.zarya.client;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

public final class CoreLightMath {
    public static final int MIN_RADIUS = 8;
    public static final int MAX_RADIUS = 80;
    public static final int MAX_STEPS = 192;

    public static final double SPREAD_FALLOFF = 0.35;
    public static final double REACH_START = 0.55;
    public static final double SURFACE_MIN = 0.35;
    private static final double MIN_DIRECTION = 1e-6;

    public static final float HAZE = 0.2F;

    private CoreLightMath() {
    }

    public static int radius(float range) {
        int r = (int) Math.ceil(Math.max(2F, range)) + 1;
        return Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, r));
    }

    public static int grid(int radius) {
        return radius * 2 + 1;
    }

    public static int cells(int grid) {
        return grid * grid * grid;
    }

    public static int atlasWidth(int grid) {
        return grid;
    }

    public static int atlasHeight(int grid) {
        return grid * grid;
    }

    public static int atlasX(int x, int z, int grid) {
        return x;
    }

    public static int atlasY(int y, int z, int grid) {
        return z * grid + y;
    }

    public static int cell(int x, int y, int z, int grid) {
        return (z * grid + y) * grid + x;
    }

    public static double attenuation(double dist, double range) {
        if (dist >= range) return 0;
        double t = clamp01((dist - range * REACH_START) / (range - range * REACH_START));
        double smooth = t * t * (3 - 2 * t);
        return 1 / (1 + SPREAD_FALLOFF * dist * dist) * (1 - smooth);
    }

    public static double surface(double facing) {
        return SURFACE_MIN + (1 - SURFACE_MIN) * facing;
    }

    public static double limit(double raw, double peak) {
        return raw / (1 + raw / peak);
    }

    public static double volumeLevel(float unrest, float disk, float haze) {
        double base = clamp01(haze);
        if (disk > 0.01F) return 1;
        double t = clamp01((unrest - 1F) / 1F);
        double ramp = t * t * (3 - 2 * t);
        return base + (1 - base) * ramp;
    }

    public static final double FALLOFF_ANCHOR = 5;

    public static double falloffScale(double exponent) {
        return 0.25 * Math.pow(FALLOFF_ANCHOR, 2 - exponent);
    }

    public static double ballClearance(float ballRadius) {
        return ballRadius + 0.25;
    }

    public static boolean occluded(boolean[] solid, int grid, double[] a, double[] b, int maxSteps) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-4) return false;
        double[] dir = {dx / len, dy / len, dz / len};
        int[] cell = {(int) Math.floor(a[0]), (int) Math.floor(a[1]), (int) Math.floor(a[2])};
        int[] end = {(int) Math.floor(b[0]), (int) Math.floor(b[1]), (int) Math.floor(b[2])};
        int[] step = new int[3];
        double[] delta = new double[3];
        double[] max = new double[3];
        for (int i = 0; i < 3; i++) {
            step[i] = dir[i] >= 0 ? 1 : -1;
            delta[i] = 1 / Math.max(Math.abs(dir[i]), MIN_DIRECTION);
            double next = cell[i] + (step[i] > 0 ? 1 : 0);
            max[i] = Math.abs(next - a[i]) * delta[i];
        }
        for (int i = 0; i < maxSteps; i++) {
            if (same(cell, end)) return false;
            int axis;
            if (max[0] <= max[1] && max[0] <= max[2]) axis = 0;
            else if (max[1] <= max[2]) axis = 1;
            else axis = 2;
            if (max[axis] > len) return false;
            cell[axis] += step[axis];
            max[axis] += delta[axis];
            if (cell[0] < 0 || cell[1] < 0 || cell[2] < 0 || cell[0] >= grid || cell[1] >= grid || cell[2] >= grid) return false;
            if (same(cell, end)) return false;
            if (solid[cell(cell[0], cell[1], cell[2], grid)]) return true;
        }
        return false;
    }

    private static final int FIRST_RAYS = 8;

    public static double[][] sourceTargets(int count, double radius) {
        int n = radius <= 0 ? 1 : Math.max(1, count);
        double plastic = 1.2207440846057596;
        double a1 = 1 / plastic;
        double a2 = a1 / plastic;
        double a3 = a2 / plastic;
        double[][] out = new double[n][3];
        if (radius <= 0) return out;
        for (int j = 0; j < n; j++) {
            double u = frac(0.5 + a1 * (j + 1));
            double v = frac(0.5 + a2 * (j + 1));
            double w = frac(0.5 + a3 * (j + 1));
            double z = 1 - 2 * u;
            double ring = Math.sqrt(Math.max(0, 1 - z * z));
            double phi = 2 * Math.PI * v;
            double rad = radius * Math.cbrt(w);
            out[j][0] = rad * ring * Math.cos(phi);
            out[j][1] = rad * z;
            out[j][2] = rad * ring * Math.sin(phi);
        }
        return out;
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    public static byte[] visibilityField(boolean[] solid, int grid, int radius, float ballRadius, int rays,
                                         double sourceRadius, int threads) {
        byte[] out = new byte[solid.length];
        int g = grid;
        double centre = radius + 0.5;
        double clear = ballClearance(ballRadius);
        double[][] targets = sourceTargets(rays, sourceRadius);
        int n = targets.length;
        int first = Math.min(FIRST_RAYS, n);
        boolean[] blocks = solid.clone();
        double open = Math.max(0, sourceRadius) + 0.5;
        for (int z = 0; z < g; z++) {
            for (int y = 0; y < g; y++) {
                for (int x = 0; x < g; x++) {
                    double dx = x + 0.5 - centre;
                    double dy = y + 0.5 - centre;
                    double dz = z + 0.5 - centre;
                    if (dx * dx + dy * dy + dz * dz < open * open) blocks[cell(x, y, z, g)] = false;
                }
            }
        }
        int maxSteps = Math.min(MAX_STEPS, g * 3);
        IntConsumer layer = z -> {
            double[] from = new double[3];
            double[] to = new double[3];
            for (int y = 0; y < g; y++) {
                for (int x = 0; x < g; x++) {
                    int i = cell(x, y, z, g);
                    if (solid[i]) continue;
                    from[0] = x + 0.5;
                    from[1] = y + 0.5;
                    from[2] = z + 0.5;
                    double dx = from[0] - centre;
                    double dy = from[1] - centre;
                    double dz = from[2] - centre;
                    if (Math.sqrt(dx * dx + dy * dy + dz * dz) < clear) continue;
                    int seen = 0;
                    for (int s = 0; s < first; s++) {
                        if (clearRay(blocks, g, from, to, centre, targets[s], maxSteps)) seen++;
                    }
                    if (n > first) {
                        if (seen == 0 || seen == first) {
                            seen = seen == 0 ? 0 : n;
                        } else {
                            for (int s = first; s < n; s++) {
                                if (clearRay(blocks, g, from, to, centre, targets[s], maxSteps)) seen++;
                            }
                        }
                    }
                    out[i] = (byte) Math.round(255.0 * seen / n);
                }
            }
        };
        runLayers(g, layer, threads);
        return out;
    }

    private static boolean clearRay(boolean[] blocks, int g, double[] from, double[] to, double centre, double[] target,
                                    int maxSteps) {
        to[0] = centre + target[0];
        to[1] = centre + target[1];
        to[2] = centre + target[2];
        return !occluded(blocks, g, from, to, maxSteps);
    }

    private static void runLayers(int layers, IntConsumer layer, int threads) {
        if (threads <= 1) {
            for (int z = 0; z < layers; z++) layer.accept(z);
            return;
        }
        ForkJoinPool pool = new ForkJoinPool(threads, p -> {
            ForkJoinWorkerThread worker = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(p);
            worker.setName("zarya-core-bake");
            worker.setDaemon(true);
            worker.setPriority(Thread.MIN_PRIORITY);
            return worker;
        }, null, false);
        try {
            pool.submit(() -> IntStream.range(0, layers).parallel().forEach(layer)).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The core haze bake was interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("The core haze bake failed", e.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    public static byte[] pack(boolean[] solid, int grid) {
        byte[] out = new byte[solid.length];
        int g = grid;
        for (int z = 0; z < g; z++) {
            for (int y = 0; y < g; y++) {
                for (int x = 0; x < g; x++) {
                    out[atlasY(y, z, g) * atlasWidth(g) + atlasX(x, z, g)] = (byte) (solid[cell(x, y, z, g)] ? 255 : 0);
                }
            }
        }
        return out;
    }

    private static boolean same(int[] a, int[] b) {
        return a[0] == b[0] && a[1] == b[1] && a[2] == b[2];
    }

    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
