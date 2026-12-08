package dev.mirny.zarya.client;

import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.CyclotronView;

public final class CyclotronLook {
    public static final int LEVELS = 8;
    private static final double MIN_RATE = 2;
    private static final double MAX_RATE = 14;
    private static final double STALE = 1.0;

    private CyclotronLook() {
    }

    public static double fraction(double dose) {
        return Math.max(0, Math.min(1, dose / CyclotronParts.DOSE_LIMIT));
    }

    public static int level(double dose) {
        return 1 + Math.min(LEVELS - 1, (int) (fraction(dose) * LEVELS));
    }

    public static double ticksPerSecond(double dose) {
        return MIN_RATE + (MAX_RATE - MIN_RATE) * fraction(dose);
    }

    public static boolean fresh(double secondsSincePacket) {
        return secondsSincePacket <= STALE;
    }

    public static AlertCode beacon(AlertCode code, CyclotronView view) {
        if (code != AlertCode.GREEN) return code;
        if (view.warning()) return AlertCode.YELLOW;
        if (view.faulting() || view.broken()) return AlertCode.RED;
        return AlertCode.GREEN;
    }
}
