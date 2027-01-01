package dev.mirny.zarya.client;

final class HealthMeterPaint {
    interface Canvas {
        void fill(int x, int y, int width, int height, int argb);
    }

    static final int WIDTH = 81;
    static final int HEIGHT = 14;
    static final int THIN = 11;
    static final int ICON = 9;
    static final int FOOD = 0xFFC9A46A;
    static final int ARMOR = 0xFFAEBBC7;
    static final int AIR = 0xFF33CCFF;
    private static final int PANEL = 0xD1030509;
    private static final int LINE = 0x38FFFFFF;
    private static final int EMPTY = 0x12FFFFFF;
    private static final int SHINE = 0x40FFFFFF;
    private static final int ALARM = 0x6BFF3333;
    private static final int ALARM_TRACE = 0xFFFFD9D9;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BASELINE = 8;
    private static final int BAR = WIDTH - 4 - ICON - 2;

    private HealthMeterPaint() {
    }

    static void heart(Canvas g, int x, int y, HeartTrace trace, HeartRhythm rhythm, boolean lit, double hit) {
        g.fill(x, y, WIDTH, HEIGHT, PANEL);
        if (lit) g.fill(x + 1, y + 1, WIDTH - 2, HEIGHT - 2, ALARM);
        frame(g, x, y, HEIGHT, hit > 0 ? alpha(WHITE, 0.35 + 0.65 * hit) : lit ? HeartRhythm.RED : LINE);
        int colour = hit > 0 ? WHITE : lit ? ALARM_TRACE : rhythm.colour();
        for (int i = 0; i < HeartTrace.COLUMNS; i++) {
            if (!trace.drawn(i)) continue;
            int at = y + BASELINE - trace.height(i);
            int top = at;
            int bottom = at;
            if (i > 0 && trace.drawn(i - 1)) {
                int before = y + BASELINE - trace.height(i - 1);
                if (before < at) top = before + 1;
                else if (before > at) bottom = before - 1;
            }
            double fresh = 1 - trace.age(i) / (double) HeartTrace.COLUMNS;
            g.fill(x + 2 + i, top, 1, bottom - top + 1, alpha(colour, 0.4 + 0.6 * Math.pow(fresh, 1.3)));
        }
    }

    static void strip(Canvas g, int x, int y, int height, double share, int colour, boolean iconLeft) {
        g.fill(x, y, WIDTH, height, PANEL);
        frame(g, x, y, height, LINE);
        int inset = height / 2 - 3;
        int thick = height - 2 * inset;
        int full = (int) Math.round(BAR * Math.max(0, Math.min(1, share)));
        int left = iconLeft ? x + WIDTH - 2 - BAR : x + 2;
        g.fill(left, y + inset, BAR, thick, EMPTY);
        if (full == 0) return;
        int from = iconLeft ? left : left + BAR - full;
        g.fill(from, y + inset, full, thick, colour);
        g.fill(from, y + inset, full, 1, SHINE);
    }

    private static void frame(Canvas g, int x, int y, int height, int colour) {
        g.fill(x, y, WIDTH, 1, colour);
        g.fill(x, y + height - 1, WIDTH, 1, colour);
        g.fill(x, y + 1, 1, height - 2, colour);
        g.fill(x + WIDTH - 1, y + 1, 1, height - 2, colour);
    }

    private static int alpha(int colour, double alpha) {
        return colour & 0xFFFFFF | (int) Math.round(255 * Math.min(1, alpha)) << 24;
    }
}
