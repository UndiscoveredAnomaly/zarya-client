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
import dev.mirny.zarya.panel.OverclockLive;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class OverclockScreen {
    public static final int W = 128;
    public static final int H = 80;

    private static final float MARGIN = 6;
    private static final float TEXT = 0.62F;
    private static final float ROW = 8.5F;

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
        return overclock <= 0 ? GREY : overclock < 50 ? GREEN : overclock < 100 ? AMBER : RED;
    }

    public static void draw(Canvas c, Snapshot s, float time) {
        c.layer(0);
        if (!s.powerOn() || s.outcome() == Outcome.KABOOM.ordinal()) {
            c.rect(0, 0, W, H, OFF);
            return;
        }
        c.rect(0, 0, W, H, BG);

        c.text("OVERCLOCK", MARGIN, 5, 0.9F, CYAN);
        boolean locked = OverclockLive.locked(s);
        int chip = locked ? AMBER : GREEN;
        c.rect(W - MARGIN - 38, 3, 38, 10, DIM);
        c.rect(W - MARGIN - 38, 3, 38, 1, chip);
        c.textCentered(state(s), W - MARGIN - 19, 5.5F, TEXT, chip);
        c.rect(MARGIN, 15, W - 2 * MARGIN, 1, DIM);

        double oc = s.overclock();
        int notch = Math.round((float) oc / 25);
        c.textCentered(String.format(Locale.ROOT, "%.0f%%", oc), 30, 21, 2.2F, settingColor(oc));
        for (int i = 0; i < 5; i++) {
            float x = 8 + i * 9;
            c.rect(x, 44, 7, 5, i <= notch && oc > 0 ? settingColor(oc) : 0xFF04080D);
            c.rect(x, 44, 7, 1, DIM);
        }
        c.text("0", 8, 51, 0.5F, GREY);
        c.textRight("100", 50, 51, 0.5F, GREY);

        double[] fx = effects(oc);
        String[] label = {"OUTPUT", "FUEL BURN", "PRESSURE", "STRESS"};
        String[] value = {
                String.format(Locale.ROOT, "x%.1f", fx[0]), String.format(Locale.ROOT, "x%.1f", fx[1]),
                String.format(Locale.ROOT, "x%.1f", fx[2]), String.format(Locale.ROOT, "+%.0f K", fx[3])};
        for (int i = 0; i < label.length; i++) {
            float y = 21 + i * ROW;
            c.text(label[i], 62, y, TEXT, GREY);
            c.textRight(value[i], W - MARGIN, y, TEXT, oc > 0 ? WHITE : DIM);
        }
        c.text("FEEDBACK", 62, 21 + 4 * ROW, TEXT, GREY);
        c.textRight(oc > 0 ? "ON" : "OFF", W - MARGIN, 21 + 4 * ROW, TEXT, oc > 0 ? WHITE : DIM);

        c.rect(MARGIN, 66, W - 2 * MARGIN, 1, DIM);
        String[] lines = bottomLines(s);
        boolean blink = OverclockLive.engaging(s) && ((long) (time * 3) & 1) == 0;
        c.textCentered(lines[0], W / 2F, 68, 0.55F, blink ? WHITE : locked ? AMBER : GREEN);
        if (!lines[1].isEmpty()) c.textCentered(lines[1], W / 2F, 74, 0.55F, GREY);
    }
}
