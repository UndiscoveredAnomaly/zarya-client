package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.ShiftRules;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class OutputBand {
    public static final int BAND_TRACK = 0xFFFFCC00;
    public static final int BAND_EDGE = 0xFFFFE680;

    private OutputBand() {
    }

    public static double max(Snapshot s) {
        return ShiftRules.PEAK_HOT_MW;
    }

    public static double fraction(Snapshot s) {
        return Math.max(0, Math.min(1, s.powerMw() / max(s)));
    }

    public static double[] range(Snapshot s) {
        if (s.demandMw() <= 0) return null;
        double max = max(s);
        boolean peak = s.demandMw() >= ShiftRules.PEAK_MIN_MW;
        double top = peak ? Math.max(s.demandMw(), ShiftRules.PEAK_HOT_MW) : s.demandMw();
        return new double[]{Math.min(1, s.demandMw() / max), Math.min(1, top / max)};
    }

    public static String value(Snapshot s) {
        if (s.demandMw() <= 0) return String.format(Locale.ROOT, "%,.0f MW", s.powerMw());
        return String.format(Locale.ROOT, "%,.0f / %,.0f MW", s.powerMw(), s.demandMw());
    }

    public static int colour(Snapshot s, int normal, int meeting) {
        return s.meetingDemand() ? meeting : normal;
    }

    public static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
