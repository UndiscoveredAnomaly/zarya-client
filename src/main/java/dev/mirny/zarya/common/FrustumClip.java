package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;

public final class FrustumClip {
    private FrustumClip() {
    }

    public static boolean visible(float[][] polygon) {
        List<float[]> points = new ArrayList<>(List.of(polygon));
        for (int axis = 0; axis < 3; axis++) {
            for (int side = -1; side <= 1; side += 2) {
                points = cut(points, axis, side);
                if (points.isEmpty()) return false;
            }
        }
        return true;
    }

    private static List<float[]> cut(List<float[]> points, int axis, int side) {
        List<float[]> kept = new ArrayList<>(points.size() + 1);
        for (int i = 0; i < points.size(); i++) {
            float[] from = points.get(i);
            float[] to = points.get((i + 1) % points.size());
            float a = from[3] + side * from[axis];
            float b = to[3] + side * to[axis];
            if (a > 0) kept.add(from);
            if (a > 0 != b > 0) {
                float t = a / (a - b);
                float[] edge = new float[4];
                for (int k = 0; k < 4; k++) edge[k] = from[k] + (to[k] - from[k]) * t;
                kept.add(edge);
            }
        }
        return kept;
    }
}
