package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class OutputBand {
    public static final int BAND_TRACK = 0xFFFFCC00;
    public static final int BAND_EDGE = 0xFFFFE680;

    private OutputBand() {
    }

    public static double max(Snapshot s) {
        return ReactorConstants.maxOutputMw(s.overclock() / 100);
    }

    public static double fraction(Snapshot s) {
        return Math.max(0, Math.min(1, s.powerMw() / max(s)));
    }

    public static double[] range(Snapshot s) {
        if (s.demandMw() <= 0) return null;
        double max = max(s);
        return new double[]{Math.max(0, (s.demandMw() - ReactorConstants.DEMAND_WINDOW_MW) / max), Math.min(1, (s.demandMw() + ReactorConstants.DEMAND_WINDOW_MW) / max)};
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
