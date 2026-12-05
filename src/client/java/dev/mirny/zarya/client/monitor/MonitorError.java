package dev.mirny.zarya.client.monitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class MonitorError {
    private static final int BLACK = 0xFF000000;
    private static final int RED = 0xFFE01B24;

    private static final float GRID_W = 1235;
    private static final float GRID_H = 458;
    private static final float FRAME_LEFT = 45;
    private static final float FRAME_RIGHT = 1187;
    private static final float FRAME_TOP = 52;
    private static final float FRAME_BOTTOM = 405;
    private static final float TEXT_X = 397;
    private static final float TEXT_RIGHT = 1162;

    private MonitorError() {
    }

    static void draw(Canvas c, int code) {
        draw(c, code, MonitorScreens.W, MonitorScreens.H);
    }

    static void draw(Canvas c, int code, int w, int h) {
        float margin = 14;
        float s = Math.min((w - 2 * margin) / GRID_W, (h - 2 * margin) / GRID_H);
        paint(c, code, w, h, (w - GRID_W * s) / 2, (h - GRID_H * s) / 2, s, s);
    }

    static void drawFilled(Canvas c, int code, int w, int h, float inset) {
        float sx = (w - 2 * inset) / (FRAME_RIGHT - FRAME_LEFT);
        float sy = (h - 2 * inset) / (FRAME_BOTTOM - FRAME_TOP);
        paint(c, code, w, h, inset - FRAME_LEFT * sx, inset - FRAME_TOP * sy, sx, sy);
    }

    private static void paint(Canvas c, int code, int w, int h, float ox, float oy, float sx, float sy) {
        float s = Math.min(sx, sy);
        c.layer(0);
        c.rect(0, 0, w, h, BLACK);
        float line = Math.max(2F, 4 * s);

        c.layer(1);
        frame(c, ox + FRAME_LEFT * sx, oy + FRAME_TOP * sy, ox + FRAME_RIGHT * sx, oy + FRAME_BOTTOM * sy, line);

        bracket(c, ox, oy, sx, sy, 68, 145, true);
        bracket(c, ox, oy, sx, sy, 370, 294, false);

        float cx = ox + 219.5F * sx;
        float cy = oy + 229F * sy;
        float arm = 86.5F * s;
        float half = 15 * s;
        bar(c, cx - arm, cy - arm, cx + arm, cy + arm, half);
        bar(c, cx + arm, cy - arm, cx - arm, cy + arm, half);

        float x = ox + TEXT_X * sx;
        float maxWidth = (TEXT_RIGHT - TEXT_X) * sx;

        float title = fit(c, "FATAL SYSTEM ERROR", 3F, maxWidth);
        c.text("FATAL SYSTEM ERROR", x, oy + 93 * sy, title, RED);
        c.rect(x - 2 * sx, oy + 152 * sy, maxWidth + 2 * sx, Math.max(1.5F, 3 * s), RED);

        float sub = fit(c, "MAINFRAME CONNECTION LOST", 2.5F, maxWidth);
        c.text("MAINFRAME CONNECTION LOST", x, oy + 164 * sy, sub, RED);

        String[] body = {
                "POSSIBLE CRASH DETECTED, SYSTEM REPAIR IN PROGRESS. IF THIS IS",
                "A REOCCURRING ISSUE, PLEASE CONTACT CHIEF INSTALLATION",
                String.format(Locale.ROOT, "TECHNICIAN PERSONNEL. [ABSOLUTE SERVICE DENIAL - %02d]", code)};
        float small = 1.2F;
        for (String text : body) small = Math.min(small, fit(c, text, small, maxWidth));
        for (int i = 0; i < body.length; i++) c.text(body[i], x, oy + (225 + i * 27) * sy, small, RED);

        hazard(c, ox + 395 * sx, oy + 330 * sy, ox + 1163 * sx, oy + 380 * sy, s, RED);
    }

    private static float fit(Canvas c, String text, float wanted, float maxWidth) {
        float width = c.textWidth(text, wanted);
        return width <= maxWidth ? wanted : wanted * maxWidth / width;
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1, float t) {
        c.rect(x0, y0, x1 - x0, t, RED);
        c.rect(x0, y1 - t, x1 - x0, t, RED);
        c.rect(x0, y0, t, y1 - y0, RED);
        c.rect(x1 - t, y0, t, y1 - y0, RED);
    }

    private static void bracket(Canvas c, float ox, float oy, float sx, float sy, float edge, float tabEnd, boolean left) {
        float thick = 23 * sx;
        float tab = 23 * sy;
        float top = oy + 77 * sy;
        float bottom = oy + 379 * sy;
        float xe = ox + edge * sx;
        float xt = ox + tabEnd * sx;
        float bar = left ? xe : xe - thick;
        c.rect(bar, top, thick, bottom - top, RED);
        float tabX = Math.min(xe, xt);
        float tabW = Math.abs(xt - xe);
        c.rect(tabX, top, tabW, tab, RED);
        c.rect(tabX, bottom - tab, tabW, tab, RED);
    }

    static void bar(Canvas c, float x0, float y0, float x1, float y1, float half) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / len * half;
        float ny = dx / len * half;
        c.quad(x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, x0 - nx, y0 - ny, RED);
    }

    static void hazard(Canvas c, float x0, float y0, float x1, float y1, float s, int color) {
        float period = 56 * s;
        float width = 33 * s;
        float lean = (y1 - y0) * 0.95F;
        for (float base = x0 - lean - period; base < x1; base += period) {
            float[][] poly = {{base, y1}, {base + width, y1}, {base + width + lean, y0}, {base + lean, y0}};
            List<float[]> clipped = clipX(poly, x0, x1);
            for (int i = 1; i + 1 < clipped.size(); i++) {
                float[] a = clipped.get(0);
                float[] b = clipped.get(i);
                float[] d = clipped.get(i + 1);
                c.tri(a[0], a[1], b[0], b[1], d[0], d[1], color);
            }
        }
    }

    private static List<float[]> clipX(float[][] poly, float xMin, float xMax) {
        List<float[]> out = new ArrayList<>(List.of(poly));
        out = clipEdge(out, xMin, true);
        return clipEdge(out, xMax, false);
    }

    private static List<float[]> clipEdge(List<float[]> in, float x, boolean keepRight) {
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < in.size(); i++) {
            float[] a = in.get(i);
            float[] b = in.get((i + 1) % in.size());
            boolean aIn = keepRight ? a[0] >= x : a[0] <= x;
            boolean bIn = keepRight ? b[0] >= x : b[0] <= x;
            if (aIn) out.add(a);
            if (aIn != bIn) {
                float t = (x - a[0]) / (b[0] - a[0]);
                out.add(new float[]{x, a[1] + t * (b[1] - a[1])});
            }
        }
        return out;
    }
}
