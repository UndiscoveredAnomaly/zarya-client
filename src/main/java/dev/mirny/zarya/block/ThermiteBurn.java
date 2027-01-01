package dev.mirny.zarya.block;

import java.util.Arrays;

public final class ThermiteBurn {
    public static final int CELLS = 16;
    public static final int DEPTH = 16;
    public static final int SOLID = 0xFFFF;
    public static final double SPREAD = 0.42;
    public static final double DIG = 0.48;
    public static final double SPARKS_FROM = 0.45;
    public static final double STAIN = 0.53;
    public static final int BURN_TICKS = 600;
    public static final int COOL_TICKS = 400;

    private ThermiteBurn() {
    }

    private static double hash(long seed, int x, int y, int z) {
        long h = seed * 0x9E3779B97F4A7C15L + x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L + z * 0x27D4EB2F165667C5L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return (h >>> 11) / (double) (1L << 53);
    }

    private static double smooth(long seed, double x, double y) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        double fx = x - x0;
        double fy = y - y0;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        double a = hash(seed, x0, y0, 0);
        double b = hash(seed, x0 + 1, y0, 0);
        double c = hash(seed, x0, y0 + 1, 0);
        double d = hash(seed, x0 + 1, y0 + 1, 0);
        double low = a + (b - a) * fx;
        double high = c + (d - c) * fx;
        return low + (high - low) * fy;
    }

    public static boolean inside(int width, int height, int cx, int cy) {
        return cx >= 0 && cy >= 0 && cx < width * CELLS && cy < height * CELLS;
    }

    public static double distance(long seed, int width, int height, int cx, int cy) {
        double u = (cx + 0.5) / (width * CELLS) * 2 - 1;
        double v = (cy + 0.5) / (height * CELLS) * 2 - 1;
        return Math.sqrt((u * u + v * v) / 2) + (smooth(seed, cx / 6.0, cy / 6.0) - 0.5) * 0.24;
    }

    private static int thickness(long seed, int along, int k, int most) {
        double n = smooth(seed, along / 2.5, k / 3.0) * 0.8 + hash(seed, along, k, 3) * 0.2;
        return Math.min(most, 1 + (int) (n * most));
    }

    public static int frame(long seed, int width, int height, boolean wall, int cx, int cy) {
        int w = width * CELLS;
        int h = height * CELLS;
        int left = cx;
        int right = w - 1 - cx;
        int bottom = cy;
        int top = h - 1 - cy;
        int mask = 0;
        for (int k = 0; k < DEPTH; k++) {
            boolean kept = left < thickness(seed ^ 11, cy, k, 3)
                    || right < thickness(seed ^ 23, cy, k, 3)
                    || bottom < (wall ? 1 : thickness(seed ^ 37, cx, k, 3))
                    || top < thickness(seed ^ 41, cx, k, wall ? 2 : 3)
                    || Math.min(left, right) + Math.min(bottom, top) < 2 + thickness(seed ^ 53, (cx < w / 2 ? 0 : 7) + (cy < h / 2 ? 0 : 13), k, 3);
            if (kept) mask |= 1 << k;
        }
        return mask;
    }

    public static int depth(long seed, int width, int height, int cx, int cy, double progress) {
        double share = (progress - distance(seed, width, height, cx, cy) * SPREAD) / DIG;
        if (share <= 0) return 0;
        if (share >= 1) return DEPTH;
        double rough = (smooth(seed ^ 71, cx / 1.7, cy / 1.7) - 0.5) * 4;
        return Math.max(0, Math.min(DEPTH, (int) Math.round(share * (DEPTH + 4) - 2 + rough)));
    }

    public static int[] solid(long seed, int width, int height, boolean wall, double progress) {
        int w = width * CELLS;
        int h = height * CELLS;
        int[] mask = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int gone = depth(seed, width, height, x, y, progress);
                mask[y * w + x] = (SOLID << gone & SOLID) | frame(seed, width, height, wall, x, y);
            }
        }
        return attached(mask, w, h);
    }

    static int[] attached(int[] mask, int w, int h) {
        int[] reached = new int[mask.length];
        int[] queue = new int[mask.length];
        boolean[] queued = new boolean[mask.length];
        int head = 0;
        int count = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (x != 0 && y != 0 && x != w - 1 && y != h - 1) continue;
                int at = y * w + x;
                reached[at] = mask[at];
                queued[at] = true;
                queue[count++] = at;
            }
        }
        while (count > 0) {
            int at = queue[head];
            head = (head + 1) % queue.length;
            count--;
            queued[at] = false;
            int x = at % w;
            int y = at / w;
            int[] around = {x > 0 ? at - 1 : -1, x < w - 1 ? at + 1 : -1, y > 0 ? at - w : -1, y < h - 1 ? at + w : -1};
            for (int next : around) {
                if (next < 0) continue;
                int grown = reached[next] | (reached[at] & mask[next]);
                for (int before = -1; before != grown; ) {
                    before = grown;
                    grown |= ((grown << 1) | (grown >>> 1)) & mask[next];
                }
                if (grown == reached[next]) continue;
                reached[next] = grown;
                if (!queued[next]) {
                    queued[next] = true;
                    queue[(head + count++) % queue.length] = next;
                }
            }
        }
        return reached;
    }

    public static int[] left(long seed, int width, int height, boolean wall) {
        int w = width * CELLS;
        int[] mask = new int[w * height * CELLS];
        Arrays.setAll(mask, i -> frame(seed, width, height, wall, i % w, i / w));
        return mask;
    }
}
