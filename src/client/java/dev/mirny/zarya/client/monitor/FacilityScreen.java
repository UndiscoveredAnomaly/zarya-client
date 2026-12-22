package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Snapshot;

final class FacilityScreen {
    private static final String[] LABEL = {"FACILITY POWER", "RCMS", "EVACUATION", "REACTOR", "TIME"};
    private static final String[] SHORT = {"POWER", "RCMS", "EVAC", "REACTOR", "TIME"};
    private static final String[] TALL = {"POWER", "RCMS", "EVACUATION", "REACTOR", "TIME"};

    private FacilityScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time, double p4Age) {
        normal(c, size, w, h, s, time);
    }

    static int op(int colour) {
        return colour == GREEN ? Op.OK : colour == RED ? Op.AL : colour == AMBER ? Op.WARN : colour == GREY ? Op.DIM2 : Op.FV;
    }

    private static void normal(Canvas raw, MiniMonitorSize size, int fw, int fh, Snapshot s, float time) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        ScreenLogic.EvacStage stage = ScreenLogic.evacStage(s.evacAge(), s.evacDepartAt());
        boolean offline = s.mode() == Mode.OFFLINE.ordinal();
        boolean evacClosed = stage == ScreenLogic.EvacStage.CLOSED;
        String evac = evacClosed ? "CLOSED" : DressingScreens.shortStage(stage);
        if (size == MiniMonitorSize.W3H2 && !evacClosed) {
            evac = evac + " " + DressingScreens.countdown(ScreenLogic.evacSecondsToNext(s.evacAge(), s.evacDepartAt()));
        }
        String[] label = {"FACILITY POWER", "RCMS", "REACTOR", ScreenLogic.evacName(s.evacTransfer()), "TIME"};
        String[] value = {DressingScreens.powerWord(s), s.rcmsLinked() ? "CONNECTED" : "SEVERED", offline ? "OFFLINE" : "ONLINE",
                evac, ScreenLogic.clock(time)};
        int[] color = {op(DressingScreens.powerColor(s)), s.rcmsLinked() ? Op.OK : Op.AL, offline ? Op.DIM2 : Op.OK,
                evacClosed ? Op.DIM2 : Op.AL, Op.FV};
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "FACILITY STATUS", s.alertCode(), null, 0, "DATUM - FACILITY MANAGEMENT", footer);
        float y1 = Op.bottom(h, footer);
        if (size == MiniMonitorSize.W3H2) {
            float rh = (y1 - y - 12) / 2;
            for (int i = 0; i < 5; i++) {
                int row = i < 3 ? 0 : 1;
                int per = row == 0 ? 3 : 2;
                int k = row == 0 ? i : i - 3;
                float cw = (w - 28 - (per - 1) * 12) / per;
                float x = 14 + k * (cw + 12);
                float yy = y + row * (rh + 12);
                Op.fpl(c, x, yy, cw, rh, label[i], null, 0);
                float mid = yy + 32 + (rh - 32) / 2;
                float px = Op.fit(c, value[i], 52, cw - 80);
                if (color[i] != Op.FV) Op.sq(c, x + 26, mid, 11, color[i] == Op.DIM2 ? Op.DIM : color[i]);
                Op.t(c, value[i], x + (color[i] != Op.FV ? 50 : 26), mid + px * 0.35F, px, color[i]);
            }
            return;
        }
        Op.F[] f = new Op.F[5];
        for (int i = 0; i < 5; i++) f[i] = new Op.F(label[i], value[i], "", 0, color[i]);
        if (size == MiniMonitorSize.W2H1) f = new Op.F[]{f[0], f[2], f[3], f[4]};
        int cols = size == MiniMonitorSize.W1H2 ? 1 : size == MiniMonitorSize.W3H1 ? 5 : 2;
        Op.grid(c, 14, y, w - 28, y1 - y, f, cols, 10);
    }
}
