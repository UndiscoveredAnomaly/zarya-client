package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OverclockLive {
    public static final double PRESSURE_FULL = 16000;

    private static final Pattern BAR = Pattern.compile("oc_(set|out|stress|fuel|eng|press|rail)_(\\d+)");

    private OverclockLive() {
    }

    public static boolean free(Snapshot s) {
        return s.powerOn() && s.mode() == Mode.OFFLINE.ordinal() && s.outcome() == Outcome.NONE.ordinal();
    }

    public static boolean locked(Snapshot s) {
        return s.mode() != Mode.OFFLINE.ordinal();
    }

    public static double effect(Snapshot s) {
        return s.overclock() / 100 * s.overclockRamp();
    }

    public static boolean engaging(Snapshot s) {
        return s.overclock() > 0 && s.overclockRamp() > 0 && s.overclockRamp() < 1;
    }

    public static double outputShare(Snapshot s) {
        return clamp(s.powerMw() / ReactorConstants.maxOutputMw(s.overclock() / 100));
    }

    public static double railStress(Snapshot s) {
        double worst = 0;
        for (double v : s.massStress()) worst = Math.max(worst, v);
        return clamp(worst / 100);
    }

    static int segments(double fraction, int count) {
        return (int) Math.ceil(clamp(fraction) * count - 1e-9);
    }

    private static double clamp(double v) {
        return Double.isNaN(v) ? 0 : Math.max(0, Math.min(1, v));
    }

    private static boolean blink(double time) {
        return ((long) (time * 3) & 1) == 0;
    }

    public static boolean lamp(String id, Snapshot s, double time) {
        switch (id) {
            case "oc_free":
                return free(s);
            case "oc_locked":
                return locked(s);
            case "oc_on":
                return s.overclock() > 0 && s.overclockRamp() > 0 && (!engaging(s) || blink(time));
            default:
                break;
        }
        Matcher m = BAR.matcher(id);
        if (!m.matches()) return false;
        int i = Integer.parseInt(m.group(2));
        return switch (m.group(1)) {
            case "set" -> i == 4 - PanelDefs.level(s.overclock(), 5);
            case "out" -> i < segments(outputShare(s), 6);
            case "stress" -> i < segments(s.stress() / 100, 6);
            case "fuel" -> Double.isNaN(s.fuel()) || i < segments(s.fuel() / 100, 9);
            case "eng" -> i < segments(effect(s), 12);
            case "press" -> i < segments(s.pressure() / PRESSURE_FULL, 8);
            default -> i < segments(railStress(s), 8);
        };
    }
}
