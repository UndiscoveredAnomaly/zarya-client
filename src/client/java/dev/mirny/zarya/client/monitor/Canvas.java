package dev.mirny.zarya.client.monitor;

public interface Canvas {
    void layer(int layer);

    void rect(float x, float y, float w, float h, int argb);

    void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb);

    void text(String text, float x, float y, float scale, int argb);

    float textWidth(String text, float scale);

    default void quad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int argb) {
        tri(x0, y0, x1, y1, x2, y2, argb);
        tri(x0, y0, x2, y2, x3, y3, argb);
    }

    default void textRight(String text, float xRight, float y, float scale, int argb) {
        text(text, xRight - textWidth(text, scale), y, scale, argb);
    }

    default void textCentered(String text, float cx, float y, float scale, int argb) {
        text(text, cx - textWidth(text, scale) / 2, y, scale, argb);
    }

    default void disc(float cx, float cy, float r, int argb) {
        arc(cx, cy, 0, r, 0, 360, argb);
    }

    default void arc(float cx, float cy, float r0, float r1, float a0, float a1, int argb) {
        int steps = Math.max(1, (int) Math.ceil(Math.abs(a1 - a0) / 15));
        for (int i = 0; i < steps; i++) {
            double t0 = Math.toRadians(a0 + (a1 - a0) * i / steps);
            double t1 = Math.toRadians(a0 + (a1 - a0) * (i + 1) / steps);
            float dx0 = (float) Math.sin(t0);
            float dy0 = -(float) Math.cos(t0);
            float dx1 = (float) Math.sin(t1);
            float dy1 = -(float) Math.cos(t1);
            if (r0 <= 0) {
                tri(cx, cy, cx + dx0 * r1, cy + dy0 * r1, cx + dx1 * r1, cy + dy1 * r1, argb);
            } else {
                quad(cx + dx0 * r0, cy + dy0 * r0, cx + dx0 * r1, cy + dy0 * r1,
                        cx + dx1 * r1, cy + dy1 * r1, cx + dx1 * r0, cy + dy1 * r0, argb);
            }
        }
    }
}
