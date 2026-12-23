package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.panel.OverclockLive;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class OverclockScreen {
    public static final int W = 128;
    public static final int H = 80;

    private OverclockScreen() {
    }

    public static String state(Snapshot s) {
        if (OverclockLive.free(s)) return "OPEN";
        return OverclockLive.locked(s) ? "LOCKED" : "WAIT";
    }

    public static String[] bottomLines(Snapshot s) {
        if (OverclockLive.free(s)) return new String[] {"SET BEFORE START-UP.", "LOCKS WHEN ONLINE."};
        if (!OverclockLive.locked(s)) return new String[] {"FACILITY RESETTING.", ""};
        if (s.mode() == Mode.STARTUP.ordinal()) {
            return new String[] {"LOCKED.", s.overclock() > 0 ? "ENGAGES AT HANDOFF." : "NO OVERCLOCK."};
        }
        if (OverclockLive.engaging(s)) {
            return new String[] {String.format(Locale.ROOT, "ENGAGING %d%%", Math.round(s.overclockRamp() * 100)), "LOCKED UNTIL SHUTDOWN."};
        }
        return new String[] {s.overclock() > 0 ? "ENGAGED." : "NO OVERCLOCK.", "LOCKED UNTIL SHUTDOWN."};
    }

    public static double[] effects(double overclock) {
        double f = overclock / 100;
        return new double[] {1 + ReactorConstants.OC_OUTPUT * f, 1 + ReactorConstants.OC_FUEL * f, 1 + ReactorConstants.OC_PRESSURE * f, ReactorConstants.OC_STRESS_SHIFT * f};
    }

    private static int settingColor(double overclock) {
        return overclock <= 0 ? Op.DIM2 : overclock < 50 ? Op.OK : overclock < 100 ? Op.WARN : Op.AL;
    }

    static final float SCALE = 4F;

    public static void draw(Canvas raw, Snapshot s, float time) {
        raw.layer(0);
        if (!s.powerOn() || s.outcome() == Outcome.KABOOM.ordinal()) {
            raw.rect(0, 0, W, H, OFF);
            return;
        }
        Canvas c = Op.hi(raw, SCALE);
        float w = W * SCALE;
        float h = H * SCALE;
        c.rect(0, 0, w, h, Op.BG);
        boolean locked = OverclockLive.locked(s);
        c.rect(0, 0, w, 42, Op.HDR);
        Op.hline(c, 0, w, 42, 1.5F, Op.LINE);
        Op.t(c, "OVERCLOCK", 14, 32, 31, Op.TX);
        Op.tr(c, state(s), w - 14, 32, 28, locked ? Op.WARN : Op.OK);
        double oc = s.overclock();
        int notch = Math.round((float) oc / 25);
        int sc = settingColor(oc);
        float y = 50;
        float bh = 196;
        float lw = 196;
        Op.blk(c, 8, y, lw, bh, "SETTING", 25);
        Op.field(c, 18, 96, 176, 72, String.format(Locale.ROOT, "%.0f", oc), "%", 0, sc, 58);
        for (int i = 0; i < 5; i++) {
            boolean on = i <= notch && oc > 0;
            Op.box(c, 18 + i * 35.2F, 180, 29, 30, on ? sc : Op.FBG, Op.DIM, 1.5F);
        }
        Op.t(c, "0", 18, 238, 25, Op.DIM2);
        Op.tr(c, "100", 8 + lw - 10, 238, 25, Op.DIM2);
        float rx = 8 + lw + 8;
        float rw = w - 8 - rx;
        Op.blk(c, rx, y, rw, bh, "EFFECT", 25);
        double[] fx = effects(oc);
        String[] label = {"OUTPUT", "FUEL BURN", "PRESSURE", "STRESS"};
        ReactorTemps.Text shift = ReactorTemps.format(ReactorTemps.rateToKelvin(fx[3]),
                (v, u) -> Op.width(c, "+" + v + " " + u, 29) <= (rw - 20) * 0.6F);
        String[] value = {
                String.format(Locale.ROOT, "x%.1f", fx[0]), String.format(Locale.ROOT, "x%.2f", fx[1]),
                String.format(Locale.ROOT, "x%.1f", fx[2]), "+" + shift.label()};
        for (int i = 0; i < label.length; i++) {
            Op.row(c, rx + 10, 116 + i * 37, rw - 20, label[i], value[i], oc > 0 ? (i == 2 ? Op.WARN : Op.FV) : Op.DIM, 29);
        }
        String[] lines = bottomLines(s);
        boolean blink = OverclockLive.engaging(s) && ((long) (time * 3) & 1) == 0;
        Op.tc(c, lines[0], w / 2, 278, Op.fit(c, lines[0], 31, w - 20), blink ? Op.WHITE : locked ? Op.WARN : Op.OK);
        if (!lines[1].isEmpty()) Op.tc(c, lines[1], w / 2, 308, Op.fit(c, lines[1], 27, w - 20), Op.TX);
    }
}
