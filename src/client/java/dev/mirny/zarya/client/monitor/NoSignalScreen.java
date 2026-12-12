package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.dim;

final class NoSignalScreen {
    private static final int DARK = 0xFF020304;
    private static final int BAND = 0xFF07090C;
    private static final String SUB = "INPUT 1 / NO SOURCE";

    private NoSignalScreen() {
    }

    static void draw(Canvas c, int w, int h, float time) {
        c.layer(0);
        c.rect(0, 0, w, h, DARK);
        int slot = (int) (time * 10);
        float cell = 8;
        int cols = (int) Math.ceil(w / cell);
        int rows = (int) Math.ceil(h / cell);
        c.layer(1);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                double r = MonitorBsod.random(slot, x * 131 + y * 977, 0);
                int shade = 14 + (int) (r * 52);
                int color = 0xFF000000 | (shade << 16) | ((int) (shade * 0.8) << 8) | (int) (shade * 0.5);
                float cw = Math.min(cell, w - x * cell);
                float ch = Math.min(cell, h - y * cell);
                c.rect(x * cell, y * cell, cw, ch, color);
            }
        }

        float scan = ((time * 26) % h);
        c.layer(2);
        c.rect(0, scan, w, 1.5F, Op.DIM);

        float bandH = Math.min(52, h * 0.34F);
        float bandY = (h - bandH) / 2F;
        c.layer(1);
        c.rect(0, bandY, w, bandH, Op.BG);
        c.rect(0, bandY, w, 1F, Op.LINE);
        c.rect(0, bandY + bandH - 1F, w, 1F, Op.LINE);
        c.layer(2);
        float scale = MiniScreens.fit(c, "NO SIGNAL", Math.min(3.4F, bandH * 0.5F / 9), w - 16);
        float titleY = bandY + bandH * 0.12F;
        c.textCentered("NO SIGNAL", w / 2F, titleY, scale, Op.WARN);
        float sub = MiniScreens.fit(c, SUB, DressingScreens.MIN_TEXT, w - 16);
        c.textCentered(SUB, w / 2F, titleY + 9 * scale + 4, sub, Op.DIM2);
    }
}
