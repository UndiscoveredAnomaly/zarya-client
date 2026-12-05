package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;

import dev.mirny.zarya.common.QpuHealth;
import dev.mirny.zarya.common.Snapshot;

public final class QpuStatusScreen {
    private static final float MARGIN = 12;
    private static final int OKAY = 0xFF9BE05C;

    private QpuStatusScreen() {
    }

    static int colour(QpuHealth health, boolean pulled) {
        if (pulled) return GREY;
        return switch (health) {
            case NOMINAL -> GREEN;
            case OKAY -> OKAY;
            case DEGRADED -> YELLOW;
            case CRITICAL -> AMBER;
            case OFFLINE -> RED;
        };
    }

    static String label(QpuHealth health, boolean pulled) {
        return pulled ? "N/A" : health.display;
    }

    public static void draw(Canvas c, int w, int h, Snapshot s) {
        c.layer(0);
        c.rect(0, 0, w, h, BG);
        c.layer(1);
        String title = "QUANTUM PROCESSOR MONITORING";
        c.textCentered(title, w / 2F, 10, 1.7F, CYAN);
        c.rect((w - c.textWidth(title, 1.7F)) / 2F, 28, c.textWidth(title, 1.7F), 1.6F, CYAN);

        float cell = (w - 2 * MARGIN) / QpuHealth.UNITS;
        float size = Math.min(cell - 28, (h - 100) * 0.9F);
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            QpuHealth health = s.qpuHealth(i);
            boolean pulled = s.qpuPulled(i);
            int colour = colour(health, pulled);
            float cx = MARGIN + cell * (i + 0.5F);
            float top = 48;
            c.layer(1);
            c.textCentered("QPU " + (i + 1), cx, top, 1.9F, WHITE);
            chip(c, cx - size / 2, top + 26, size, colour, pulled);
            c.layer(2);
            c.textCentered(label(health, pulled), cx, top + 26 + size + 10, 1.5F, colour);
        }
        c.layer(1);
        c.rect(0, h - 20, w, 20, FOOTER);
        c.text("QPU BAY MONITOR", MARGIN, h - 14, 0.95F, FOOTER_TEXT);
    }

    private static void chip(Canvas c, float x, float y, float size, int colour, boolean dim) {
        int line = dim ? DIM : colour;
        int fill = dim ? 0xFF10181F : mix(colour, 0xFF08121C, 0.78F);
        float pad = size * 0.07F;
        c.layer(1);
        c.rect(x, y, size, size, line);
        c.rect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 0xFF08121C);
        float in = pad * 2.4F;
        float cell = (size - 2 * in) / 3;
        c.layer(2);
        for (int r = 0; r < 3; r++) {
            for (int k = 0; k < 3; k++) {
                if (r == 1 && k == 1) continue;
                c.rect(x + in + k * cell + 1.5F, y + in + r * cell + 1.5F, cell - 3, cell - 3, dim ? 0xFF1A252E : mix(colour, 0xFF08121C, 0.15F));
            }
        }
        c.rect(x + in + cell + 1.5F, y + in + cell + 1.5F, cell - 3, cell - 3, fill);
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
