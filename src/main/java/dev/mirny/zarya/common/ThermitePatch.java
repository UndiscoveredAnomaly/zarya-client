package dev.mirny.zarya.common;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public record ThermitePatch(int minU, int minV, int width, int height, Verdict verdict) {
    public static final int MAX_SIDE = 4;

    public enum Verdict { OK, TOO_BIG, NOT_RECTANGLE }

    @FunctionalInterface
    public interface Cells {
        boolean panel(int u, int v);
    }

    public static ThermitePatch find(Cells cells) {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        seen.add(key(0, 0));
        queue.add(new int[]{0, 0});
        int minU = 0;
        int maxU = 0;
        int minV = 0;
        int maxV = 0;
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            minU = Math.min(minU, at[0]);
            maxU = Math.max(maxU, at[0]);
            minV = Math.min(minV, at[1]);
            maxV = Math.max(maxV, at[1]);
            if (maxU - minU >= MAX_SIDE || maxV - minV >= MAX_SIDE) return new ThermitePatch(minU, minV, maxU - minU + 1, maxV - minV + 1, Verdict.TOO_BIG);
            for (int[] step : steps) {
                int u = at[0] + step[0];
                int v = at[1] + step[1];
                if (seen.contains(key(u, v)) || !cells.panel(u, v)) continue;
                seen.add(key(u, v));
                queue.add(new int[]{u, v});
            }
        }
        int width = maxU - minU + 1;
        int height = maxV - minV + 1;
        return new ThermitePatch(minU, minV, width, height, seen.size() == width * height ? Verdict.OK : Verdict.NOT_RECTANGLE);
    }

    private static long key(int u, int v) {
        return ((long) u << 32) | (v & 0xFFFFFFFFL);
    }
}
