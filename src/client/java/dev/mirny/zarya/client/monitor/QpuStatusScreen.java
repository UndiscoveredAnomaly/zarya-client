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

    static int opColour(QpuHealth health, boolean pulled) {
        if (pulled) return Op.DIM2;
        return switch (health) {
            case NOMINAL, OKAY -> Op.OK;
            case DEGRADED -> Op.WARN;
            case CRITICAL, OFFLINE -> Op.AL;
        };
    }

    public static void draw(Canvas raw, int fw, int fh, Snapshot s) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.layer(0);
        c.rect(0, 0, w, h, Op.BG);
        float y = Op.chrome(c, w, h, "QUANTUM PROCESSOR MONITORING", s.alertCode(), null, 0, "QPU BAY MONITOR", true);
        float y1 = Op.bottom(h, true);
        float pw = (w - 28 - 24) / QpuHealth.UNITS;
        float ph = y1 - y;
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            QpuHealth health = s.qpuHealth(i);
            boolean pulled = s.qpuPulled(i);
            int col = opColour(health, pulled);
            float x = 14 + i * (pw + 12);
            Op.fpl(c, x, y, pw, ph, "QPU " + (i + 1), null, 0);
            float size = Math.min(pw - 80, ph - 190);
            float cx = x + pw / 2;
            float cy = y + 36 + (ph - 36 - 70) / 2;
            float x0 = cx - size / 2;
            float y0 = cy - size / 2;
            c.rect(x0, y0, size, size, pulled ? Op.DIM : col);
            c.rect(x0 + 10, y0 + 10, size - 20, size - 20, Op.PAN2);
            float cell = (size - 60) / 3;
            for (int a = 0; a < 3; a++) {
                for (int b = 0; b < 3; b++) {
                    int fill = a == 1 && b == 1 ? Op.PAN : pulled ? Op.DIM : col;
                    c.rect(x0 + 20 + a * (cell + 10), y0 + 20 + b * (cell + 10), cell, cell, fill);
                }
            }
            String text = label(health, pulled);
            Op.tc(c, text, cx, y + ph - 28, Op.fit(c, text, 40, pw - 24), col);
        }
    }
}
