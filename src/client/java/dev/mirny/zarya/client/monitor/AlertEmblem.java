package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.AlertCode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class AlertEmblem {
    private record Tri(float x0, float y0, float x1, float y1, float x2, float y2, boolean cut) {
    }

    private static final Map<AlertCode, List<Tri>> CACHE = new EnumMap<>(AlertCode.class);

    private AlertEmblem() {
    }

    static void draw(Canvas c, AlertCode code, float cx, float cy, float size, int ink, int back) {
        emit(c, CACHE.computeIfAbsent(code, AlertEmblem::build), cx, cy, size / 100, ink, back);
    }

    static void check(Canvas c, float cx, float cy, float k, int ink) {
        emit(c, CACHE.computeIfAbsent(AlertCode.GREEN, AlertEmblem::build), cx, cy, k, ink, ink);
    }

    private static void emit(Canvas c, List<Tri> tris, float cx, float cy, float k, int ink, int back) {
        for (Tri t : tris) {
            c.tri(cx + t.x0 * k, cy + t.y0 * k, cx + t.x1 * k, cy + t.y1 * k, cx + t.x2 * k, cy + t.y2 * k,
                    t.cut ? back : ink);
        }
    }

    private static List<Tri> build(AlertCode code) {
        Pen pen = new Pen(new ArrayList<>(), 1, 0, 0, 1, 0, 0, null);
        switch (code) {
            case GREEN -> green(pen);
            case BLUE -> blue(pen);
            case AMBER -> amber(pen);
            case RED -> red(pen);
            case DELTA -> delta(pen);
            case GAMMA -> gamma(pen);
            case EPSILON -> epsilon(pen);
            case OMEGA -> omega(pen);
            case ALPHA -> alpha(pen);
        }
        return List.copyOf(pen.out);
    }

    private static void green(Pen p) {
        p.ring(0, 0, 43, 9, 0, 360, false);
        p.fill(false, -27, 0, -17, -10, -6, 1, 19, -24, 29, -14, -6, 21);
    }

    private static void blue(Pen p) {
        Path outer = new Path(-50, 8).quad(0, -42, 50, 8).quad(0, 58, -50, 8);
        p.fill(false, outer.points());
        p.fill(true, new Path(-37, 8).quad(0, -24, 37, 8).quad(0, 40, -37, 8).points());
        p.disc(0, 8, 15.5F, false);
        p.disc(0, 8, 6.5F, true);
        p.disc(0, 8, 4, false);
        p.disc(6, 2, 3.5F, true);
        p.stroke(false, 7, false, 0, -25, 0, -42);
        p.stroke(false, 7, false, -23, -20, -32, -35);
        p.stroke(false, 7, false, 23, -20, 32, -35);
    }

    private static void amber(Pen p) {
        p.disc(0, -36, 7, false);
        p.fill(false, new Path(-36, 26).quad(-24, 16, -24, -6).cubic(-24, -42, 24, -42, 24, -6).quad(24, 16, 36, 26).points());
        p.fill(false, roundRect(-38, 24, 76, 9, 4));
        p.fill(false, arc(0, 36, 10, 90, 270));
        p.ring(0, -4, 37, 5.5F, 240, 300, false);
        p.ring(0, -4, 48, 5.5F, 245, 295, false);
        p.ring(0, -4, 37, 5.5F, 60, 120, false);
        p.ring(0, -4, 48, 5.5F, 65, 115, false);
    }

    private static void red(Pen p) {
        float[] top = arc(0, -23, 21, -90, 90);
        float[] shackle = new float[top.length + 4];
        shackle[0] = -21;
        shackle[1] = -6;
        System.arraycopy(top, 0, shackle, 2, top.length);
        shackle[top.length + 2] = 21;
        shackle[top.length + 3] = -6;
        p.stroke(false, 11, false, shackle);
        p.fill(false, roundRect(-35, -10, 70, 56, 8));
        p.disc(0, 12, 9, true);
        p.fill(true, -4, 16, 4, 16, 7, 32, -7, 32);
    }

    private static void delta(Pen p) {
        float[][] parts = {
                {-52, -4, -30, -6, -29, 3, -37, 4, -50, 12, -53, 11},
                {-31, -7, 8, -7, 8, 4, -31, 4},
                {-9, 3, 2, 3, 9, 21, -2, 23},
                {-23, 3, -15, 3, -20, 17, -28, 14},
                {7, -5, 29, -5, 29, 3, 7, 3},
                {28, -3, 52, -3, 52, 1, 28, 1},
                {43, -10, 47, -10, 47, -2, 43, -2},
                {-24, -11, -17, -11, -17, -6, -24, -6}};
        float[] clear = {-31, 2, 9, 2, 10, 24, -28, 19};
        for (int side = 0; side < 2; side++) {
            float mirror = side == 0 ? 1 : -1;
            Pen rifle = p.translate(0, -7).rotate(side == 0 ? -42 : 42).scale(mirror, 1).translate(-12, 0);
            if (mirror < 0) {
                for (float[] part : parts) rifle.stroke(true, 6, true, part);
                rifle.stroke(true, 6, true, clear);
                rifle.fill(true, clear);
            }
            for (float[] part : parts) rifle.fill(false, part);
        }
    }

    private static void gamma(Pen p) {
        float k = 92F / 520;
        Pen icon = p.scale(k, k).translate(-208, 194);
        for (float[] part : RUNNER) icon.fill(false, part);
    }

    private static void epsilon(Pen p) {
        float[][] crack = {{5, -60}, {-6, -18}, {10, -3}, {-8, 16}, {1, 60}};
        for (int side = -1; side <= 1; side += 2) {
            Pen half = p.translate(side * 10, side < 0 ? -3 : 4).rotate(side * 7);
            for (int i = 0; i + 1 < crack.length; i++) {
                float[] a = crack[i];
                float[] b = crack[i + 1];
                Pen band = half.clip(side * 70, a[1], a[0], a[1], b[0], b[1], side * 70, b[1]).scale(0.86F, 0.86F);
                float k = 104F / 442;
                Pen logo = band.scale(k, k).translate(-251, -136.5F);
                logo.fill(false, 68, 25, 434, 25, 472, 62, 472, 210, 434, 248, 68, 248, 30, 210, 30, 62);
                mark(logo, true);
            }
        }
    }

    private static void omega(Pen p) {
        float k = 100F / 335;
        mark(p.scale(k, k).translate(-247.5F, -136), false);
    }

    private static void alpha(Pen p) {
        Pen sign = p.translate(0, -3);
        sign.disc(0, 0, 9.6F, false);
        for (int blade = 60; blade <= 300; blade += 120) sign.ring(0, 0, 31.2F, 33.6F, blade - 30, blade + 30, false);
    }

    private static void mark(Pen p, boolean cut) {
        p.fill(cut, 170, 50, 215, 50, 290, 161, 290, 50, 328, 50, 328, 222, 283, 222, 210, 113, 210, 222, 170, 222);
        p.fill(cut, 80, 55, 85, 50, 150, 50, 155, 55, 155, 122, 149, 125);
        p.fill(cut, 343, 153, 349, 148, 415, 214, 415, 217, 410, 222, 348, 222, 343, 217);
    }

    private static float[] arc(float cx, float cy, float r, float from, float to) {
        int steps = Math.max(2, (int) Math.ceil(Math.abs(to - from) / 9));
        float[] out = new float[(steps + 1) * 2];
        for (int i = 0; i <= steps; i++) {
            double a = Math.toRadians(from + (to - from) * i / steps);
            out[i * 2] = cx + (float) Math.sin(a) * r;
            out[i * 2 + 1] = cy - (float) Math.cos(a) * r;
        }
        return out;
    }

    private static float[] roundRect(float x, float y, float w, float h, float r) {
        float[][] corners = {arc(x + w - r, y + r, r, 0, 90), arc(x + w - r, y + h - r, r, 90, 180),
                arc(x + r, y + h - r, r, 180, 270), arc(x + r, y + r, r, 270, 360)};
        float[] out = new float[corners[0].length * 4];
        int at = 0;
        for (float[] corner : corners) {
            System.arraycopy(corner, 0, out, at, corner.length);
            at += corner.length;
        }
        return out;
    }

    private static final class Path {
        private final List<float[]> points = new ArrayList<>();

        Path(float x, float y) {
            points.add(new float[]{x, y});
        }

        Path quad(float cx, float cy, float x, float y) {
            float[] from = points.get(points.size() - 1);
            for (int i = 1; i <= 16; i++) {
                float u = i / 16F;
                float v = 1 - u;
                points.add(new float[]{v * v * from[0] + 2 * v * u * cx + u * u * x, v * v * from[1] + 2 * v * u * cy + u * u * y});
            }
            return this;
        }

        Path cubic(float ax, float ay, float bx, float by, float x, float y) {
            float[] from = points.get(points.size() - 1);
            for (int i = 1; i <= 24; i++) {
                float u = i / 24F;
                float v = 1 - u;
                points.add(new float[]{v * v * v * from[0] + 3 * v * v * u * ax + 3 * v * u * u * bx + u * u * u * x,
                        v * v * v * from[1] + 3 * v * v * u * ay + 3 * v * u * u * by + u * u * u * y});
            }
            return this;
        }

        float[] points() {
            float[] out = new float[points.size() * 2];
            for (int i = 0; i < points.size(); i++) {
                out[i * 2] = points.get(i)[0];
                out[i * 2 + 1] = points.get(i)[1];
            }
            return out;
        }
    }

    private record Pen(List<Tri> out, float a, float b, float c, float d, float e, float f, float[] clip) {
        Pen translate(float x, float y) {
            return new Pen(out, a, b, c, d, a * x + c * y + e, b * x + d * y + f, clip);
        }

        Pen scale(float x, float y) {
            return new Pen(out, a * x, b * x, c * y, d * y, e, f, clip);
        }

        Pen rotate(float degrees) {
            float cos = (float) Math.cos(Math.toRadians(degrees));
            float sin = (float) Math.sin(Math.toRadians(degrees));
            return new Pen(out, a * cos + c * sin, b * cos + d * sin, c * cos - a * sin, d * cos - b * sin, e, f, clip);
        }

        Pen clip(float... convex) {
            return new Pen(out, a, b, c, d, e, f, device(convex));
        }

        private float[] device(float[] local) {
            float[] moved = new float[local.length];
            for (int i = 0; i < local.length; i += 2) {
                moved[i] = a * local[i] + c * local[i + 1] + e;
                moved[i + 1] = b * local[i] + d * local[i + 1] + f;
            }
            return moved;
        }

        void fill(boolean cut, float... local) {
            float[] p = device(local);
            List<Integer> ring = new ArrayList<>();
            int n = p.length / 2;
            boolean forward = area(p) > 0;
            for (int i = 0; i < n; i++) ring.add(forward ? i : n - 1 - i);
            int guard = 0;
            int i = 0;
            while (ring.size() > 2 && guard < ring.size()) {
                int size = ring.size();
                int ia = ring.get((i + size - 1) % size);
                int ib = ring.get(i % size);
                int ic = ring.get((i + 1) % size);
                float turn = cross(p, ia, ib, ic);
                if (Math.abs(turn) < 1e-5F) {
                    ring.remove(i % size);
                    guard = 0;
                } else if (turn > 0 && empty(p, ring, ia, ib, ic)) {
                    triangle(cut, p[ia * 2], p[ia * 2 + 1], p[ib * 2], p[ib * 2 + 1], p[ic * 2], p[ic * 2 + 1]);
                    ring.remove(i % size);
                    guard = 0;
                } else {
                    i++;
                    guard++;
                }
                if (!ring.isEmpty()) i %= ring.size();
            }
        }

        private static float area(float[] p) {
            float sum = 0;
            for (int i = 0; i < p.length; i += 2) {
                int j = (i + 2) % p.length;
                sum += p[i] * p[j + 1] - p[j] * p[i + 1];
            }
            return sum;
        }

        private static float cross(float[] p, int ia, int ib, int ic) {
            return (p[ib * 2] - p[ia * 2]) * (p[ic * 2 + 1] - p[ia * 2 + 1])
                    - (p[ib * 2 + 1] - p[ia * 2 + 1]) * (p[ic * 2] - p[ia * 2]);
        }

        private static boolean empty(float[] p, List<Integer> ring, int ia, int ib, int ic) {
            for (int q : ring) {
                if (same(p, q, ia) || same(p, q, ib) || same(p, q, ic)) continue;
                if (cross(p, ia, ib, q) >= 0 && cross(p, ib, ic, q) >= 0 && cross(p, ic, ia, q) >= 0) return false;
            }
            return true;
        }

        private static boolean same(float[] p, int i, int j) {
            return Math.abs(p[i * 2] - p[j * 2]) < 1e-4F && Math.abs(p[i * 2 + 1] - p[j * 2 + 1]) < 1e-4F;
        }

        private void triangle(boolean cut, float... p) {
            if (clip != null) p = clipped(p);
            for (int i = 2; i + 3 < p.length; i += 2) {
                out.add(new Tri(p[0], p[1], p[i], p[i + 1], p[i + 2], p[i + 3], cut));
            }
        }

        private float[] clipped(float[] shape) {
            float sign = area(clip) > 0 ? 1 : -1;
            for (int i = 0; i < clip.length && shape.length > 0; i += 2) {
                int j = (i + 2) % clip.length;
                float ax = clip[i];
                float ay = clip[i + 1];
                float dx = clip[j] - ax;
                float dy = clip[j + 1] - ay;
                float[] next = new float[shape.length * 2];
                int n = 0;
                for (int k = 0; k < shape.length; k += 2) {
                    int m = (k + 2) % shape.length;
                    float here = sign * (dx * (shape[k + 1] - ay) - dy * (shape[k] - ax));
                    float there = sign * (dx * (shape[m + 1] - ay) - dy * (shape[m] - ax));
                    if (here >= 0) {
                        next[n++] = shape[k];
                        next[n++] = shape[k + 1];
                    }
                    if (here >= 0 != there >= 0) {
                        float u = here / (here - there);
                        next[n++] = shape[k] + (shape[m] - shape[k]) * u;
                        next[n++] = shape[k + 1] + (shape[m + 1] - shape[k + 1]) * u;
                    }
                }
                shape = java.util.Arrays.copyOf(next, n);
            }
            return shape;
        }

        void disc(float x, float y, float r, boolean cut) {
            fill(cut, AlertEmblem.arc(x, y, r, 0, 351));
        }

        private void join(float x, float y, float r, boolean cut) {
            float[] round = new float[24];
            for (int i = 0; i < 12; i++) {
                double a = Math.toRadians(i * 30);
                round[i * 2] = x + (float) Math.sin(a) * r;
                round[i * 2 + 1] = y - (float) Math.cos(a) * r;
            }
            fill(cut, round);
        }

        void ring(float x, float y, float r, float width, float from, float to, boolean cut) {
            float[] inner = AlertEmblem.arc(x, y, r - width / 2, from, to);
            float[] outer = AlertEmblem.arc(x, y, r + width / 2, from, to);
            for (int i = 0; i + 3 < inner.length; i += 2) {
                fill(cut, outer[i], outer[i + 1], outer[i + 2], outer[i + 3], inner[i + 2], inner[i + 3], inner[i], inner[i + 1]);
            }
        }

        void stroke(boolean cut, float width, boolean closed, float... p) {
            int n = p.length / 2;
            float half = width / 2;
            for (int i = 0; i < (closed ? n : n - 1); i++) {
                int j = (i + 1) % n;
                float dx = p[j * 2] - p[i * 2];
                float dy = p[j * 2 + 1] - p[i * 2 + 1];
                float len = (float) Math.hypot(dx, dy);
                if (len < 1e-3F) continue;
                float nx = -dy / len * half;
                float ny = dx / len * half;
                fill(cut, p[i * 2] + nx, p[i * 2 + 1] + ny, p[j * 2] + nx, p[j * 2 + 1] + ny,
                        p[j * 2] - nx, p[j * 2 + 1] - ny, p[i * 2] - nx, p[i * 2 + 1] - ny);
                if (closed || j < n - 1) join(p[j * 2], p[j * 2 + 1], half, cut);
            }
        }
    }

    private static final float[][] RUNNER = {
            {
            320, -400, 318.1F, -412.8F, 313.5F, -424, 306.1F, -433.8F, 296, -442, 284, -446.5F, 272, -448, 260, -446.5F, 248,
                -442, 237.9F, -433.8F, 230.5F, -424, 225.9F, -412.8F, 224, -400, 225.9F, -387.2F, 230.5F, -376, 237.9F, -366.2F, 248,
                -358, 260, -353.5F, 272, -352, 284, -353.5F, 296, -358, 306.1F, -366.2F, 313.5F, -376, 318.1F, -387.2F},
            {
            126, -272, 133.9F, -279, 142.8F, -284, 152.4F, -287, 163, -288, 164.5F, -288, 166, -288, 167.5F, -288, 169, -288,
                138, -194, 135.4F, -183.1F, 134.5F, -172.5F, 135.4F, -162.1F, 138, -152, 142.2F, -142.4F, 148, -133.8F, 155.2F, -125.9F,
                164, -119, 251, -66, 225, 23, 224.1F, 29.4F, 224.2F, 35.8F, 225.6F, 41.9F, 228, 48, 231.4F, 53.1F, 235.8F, 57.2F, 240.9F,
                60.6F, 247, 63, 253.4F, 63.9F, 259.8F, 63.8F, 265.9F, 62.4F, 272, 60, 277.1F, 56.6F, 281.2F, 52.2F, 284.6F, 47.1F, 287, 41,
                316, -60, 317.4F, -67.5F, 317.5F, -75, 316.4F, -82.5F, 314, -90, 310.9F, -97.1F, 306.8F, -103.2F, 301.4F, -108.6F, 295,
                -113, 238, -149, 269, -231, 274, -219, 280.7F, -206.2F, 288.8F, -194.8F, 298.2F, -184.7F, 309, -176, 321.4F, -169,
                334.5F, -164, 348.4F, -161, 363, -160, 384, -160, 390.7F, -160.6F, 396.8F, -162.2F, 402.2F, -165.1F, 407, -169, 410.9F,
                -173.8F, 413.8F, -179.2F, 415.4F, -185.3F, 416, -192, 415.4F, -198.7F, 413.8F, -204.8F, 410.9F, -210.2F, 407, -215, 402.2F,
                -218.9F, 396.8F, -221.8F, 390.7F, -223.4F, 384, -224, 363, -224, 353.2F, -225.6F, 345, -229.5F, 338.2F, -235.6F, 333,
                -244, 327, -259, 312.9F, -283.8F, 294.8F, -304.2F, 272.4F, -320.3F, 246, -332, 198, -347, 189.4F, -349.2F, 180.8F,
                -350.8F, 171.9F, -351.7F, 163, -352, 139.9F, -349.5F, 118.5F, -343, 98.9F, -332.5F, 81, -318, 57, -295, 53.1F, -289.8F,
                50.2F, -284.2F, 48.6F, -278.3F, 48, -272, 48.6F, -265.7F, 50.2F, -259.8F, 53.1F, -254.2F, 57, -249, 62.2F, -245.1F, 67.8F,
                -242.2F, 73.7F, -240.6F, 80, -240, 86.3F, -240.6F, 92.2F, -242.2F, 97.8F, -245.1F, 103, -249},
            {
            91, -96, 32, -96, 91, -96, 32, -96, 25.3F, -95.4F, 19.2F, -93.8F, 13.8F, -90.9F, 9, -87, 5.1F, -82.2F, 2.2F, -76.8F, 0.6F,
                -70.7F, 0, -64, 0.6F, -57.3F, 2.2F, -51.2F, 5.1F, -45.8F, 9, -41, 13.8F, -37.1F, 19.2F, -34.2F, 25.3F, -32.6F, 32, -32, 102,
                -32, 116, -34.1F, 128, -39.5F, 138, -48.1F, 146, -60, 157, -86, 148, -92, 135.5F, -101.2F, 125, -111.8F, 116.5F,
                -123.7F, 110, -137}};
}
