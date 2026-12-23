package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MiniMonitorSize;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.TRACK;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;
import static dev.mirny.zarya.client.monitor.MonitorScreens.fmt;

import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;

public final class CoolantScreen {
    private CoolantScreen() {
    }

    record Pump(String state, int colour, double flow) {
    }

    static Pump feed(Snapshot s, int i) {
        boolean on = s.reservoirPumpOn(i);
        double speed = s.reservoirPumpSpeed(i);
        if (!s.powerOn()) return new Pump("NO PWR", Op.WARN, 0);
        if (on && speed >= 1) return new Pump("RUN", Op.OK, 1);
        if (on) return new Pump("STARTING", Op.WARN, speed);
        if (speed > 0) return new Pump("STOPPING", Op.WARN, speed);
        return new Pump("STOP", Op.AL, 0);
    }

    static Pump main(Snapshot s, int i) {
        boolean broken = s.pumpBroken(i);
        boolean on = s.pumpOn(i);
        return new Pump(broken ? "FAULT" : on ? "RUN" : "OFF", broken ? Op.AL : on ? Op.OK : Op.WARN, s.pumpLevel()[i] / 100);
    }

    public static void draw(Canvas c, int w, int h, Snapshot s, float time) {
        draw(c, w, h, s, time, MiniMonitorSize.W3H2);
    }

    public static void draw(Canvas raw, int fw, int fh, Snapshot s, float time, MiniMonitorSize size) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        double level = Math.max(0, Math.min(1, s.reservoir() / 100));
        int ls = level < ReactorConstants.RESERVOIR_LOW / 100 ? 2 : level < 0.5 ? 1 : 0;
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "COOLANT RESERVOIR", s.alertCode(), size == MiniMonitorSize.W3H2 ? "CC-04" : null, Op.DIM2,
                "COOLANT CONTROL - RESERVOIR FEED", footer);
        float y1 = Op.bottom(h, footer);
        if (size != MiniMonitorSize.W3H2) {
            java.util.List<Op.F> f = new java.util.ArrayList<>();
            f.add(new Op.F("RESERVOIR LEVEL", Op.pct(level * 100) + " %", "", ls, ls == 0 ? Op.WATER : 0));
            for (int i = 0; i < ReactorConstants.RESERVOIR_PUMPS; i++) {
                Pump p = feed(s, i);
                f.add(new Op.F("P-20" + (i + 1) + " FEED", p.state + " " + Op.pct(p.flow * 100) + " %", "", 0, p.colour));
            }
            for (int i = 0; i < ReactorConstants.PUMPS; i++) {
                Pump p = main(s, i);
                f.add(new Op.F("P-10" + (i + 1) + " MAIN", p.state + " " + Op.pct(p.flow * 100) + " %", "", 0, p.colour));
            }
            int cols = size == MiniMonitorSize.W1H2 ? 1 : size == MiniMonitorSize.W3H1 ? 4 : 2;
            Op.F[] items = f.toArray(new Op.F[0]);
            if (cols == 2) items = java.util.Arrays.copyOf(items, 6);
            Op.grid(c, 14, y, w - 28, y1 - y, items, cols, 10);
            return;
        }
        float rh = 180;
        Op.blk(c, 14, y, w - 28, rh, "RESERVOIR LEVEL", 30);
        Op.field(c, 28, y + 62, 240, 104, Op.pct(level * 100), "%", ls, ls == 0 ? Op.WATER : 0, 66);
        Op.lbar(c, 286, y + 66, w - 28 - 286, 66, level, ls == 2 ? Op.AL : Op.WATER, ReactorConstants.RESERVOIR_LOW / 100, 52);
        Op.t(c, "0", 286, y + 164, 20, Op.DIM2);
        Op.tr(c, "100", w - 28, y + 164, 20, Op.DIM2);
        float y2 = y + rh + 12;
        float bh = y1 - y2;
        float cw = (w - 28 - 12) / 2;
        for (int col = 0; col < 2; col++) {
            float x = 14 + col * (cw + 12);
            Op.blk(c, x, y2, cw, bh, col == 0 ? "FEED PUMPS" : "MAIN PUMPS", 28);
            int n = col == 0 ? ReactorConstants.RESERVOIR_PUMPS : ReactorConstants.PUMPS;
            float ph = (bh - 60) / n;
            for (int i = 0; i < n; i++) {
                Pump p = col == 0 ? feed(s, i) : main(s, i);
                float yy = y2 + 54 + i * ph;
                Op.box(c, x + 10, yy, cw - 20, ph - 8, Op.PAN2, Op.DIM, 1.5F);
                c.rect(x + 10, yy, 10, ph - 8, p.colour);
                float nw = Op.t(c, (col == 0 ? "P-20" : "P-10") + (i + 1), x + 34, yy + 36, 36, Op.TX);
                String flow = Op.pct(p.flow * 100) + " %";
                float vw = Op.tr(c, flow, x + cw - 24, yy + 36, 36, Op.FV);
                Op.t(c, p.state, x + 56 + nw, yy + 36, Op.fit(c, p.state, 36, cw - 20 - 70 - nw - vw), p.colour);
                Op.lbar(c, x + 34, yy + ph - 38, cw - 58, 22, p.flow, p.colour == Op.OK ? Op.WATER : p.colour, -1, 32);
            }
        }
    }
}
