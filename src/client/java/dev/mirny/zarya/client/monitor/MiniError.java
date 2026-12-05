package dev.mirny.zarya.client.monitor;

import java.util.Locale;

final class MiniError {
    private static final int BLACK = 0xFF000000;
    private static final int RED = 0xFFE01B24;
    private static final int NARROW = 150;
    private static final int SHORT = 150;

    private MiniError() {
    }

    static void draw(Canvas c, int code, int w, int h) {
        if (w >= NARROW && h < SHORT) {
            MonitorError.drawFilled(c, code, w, h, 3F);
            return;
        }
        if (w >= NARROW) {
            MonitorError.draw(c, code, w, h);
            return;
        }
        c.layer(0);
        c.rect(0, 0, w, h, BLACK);
        c.layer(1);
        float margin = 8;
        float width = w - 2 * margin;
        frame(c, 4, 4, w - 4, h - 4, 2.5F);

        float cx = w / 2F;
        float cy = 38;
        float half = 22;
        c.rect(cx - half - 12, cy - half, 6, 2 * half, RED);
        c.rect(cx - half - 12, cy - half, 14, 6, RED);
        c.rect(cx - half - 12, cy + half - 6, 14, 6, RED);
        c.rect(cx + half + 6, cy - half, 6, 2 * half, RED);
        c.rect(cx + half - 2, cy - half, 14, 6, RED);
        c.rect(cx + half - 2, cy + half - 6, 14, 6, RED);
        MonitorError.bar(c, cx - 14, cy - 14, cx + 14, cy + 14, 3.5F);
        MonitorError.bar(c, cx + 14, cy - 14, cx - 14, cy + 14, 3.5F);

        float y = 72;
        float scale = MiniScreens.fit(c, "SYSTEM", 2.4F, width);
        for (String word : new String[]{"FATAL", "SYSTEM", "ERROR"}) {
            c.textCentered(word, cx, y, scale, RED);
            y += 8 * scale + 3;
        }
        c.rect(margin, y + 1, width, 2, RED);
        y += 8;
        y = lines(c, "MAINFRAME CONNECTION LOST", width, y, 1F, margin);
        y += 6;
        y = lines(c, "POSSIBLE CRASH DETECTED, SYSTEM REPAIR IN PROGRESS.", width, y, 0.8F, margin);
        y += 4;
        lines(c, String.format(Locale.ROOT, "[ABSOLUTE SERVICE DENIAL - %02d]", code), width, y, 0.8F, margin);

        MonitorError.hazard(c, margin + 2, h - 17, w - margin - 2, h - 9, 0.22F, RED);
    }

    private static float lines(Canvas c, String text, float width, float y, float scale, float x) {
        for (String line : MonitorBsod.wrap(c, text, width, scale)) {
            c.text(line, x, y, scale, RED);
            y += 8 * scale + 2;
        }
        return y;
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1, float t) {
        c.rect(x0, y0, x1 - x0, t, RED);
        c.rect(x0, y1 - t, x1 - x0, t, RED);
        c.rect(x0, y0 + t, t, y1 - y0 - 2 * t, RED);
        c.rect(x1 - t, y0 + t, t, y1 - y0 - 2 * t, RED);
    }
}
