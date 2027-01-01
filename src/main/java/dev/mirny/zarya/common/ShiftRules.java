package dev.mirny.zarya.common;

public final class ShiftRules {
    public static final double BLOCK = 2 * 60 * 60;
    public static final double BLOCK_QUOTA_MWH = 2300;
    public static final double MIN_PERIOD = 20 * 60;
    public static final double MAX_PERIOD = 40 * 60;

    public static final double PEAK_FIRST = 30 * 60;
    public static final double PEAK_FIRST_SPREAD = 5 * 60;
    public static final double PEAK_EVERY = 75 * 60;
    public static final double PEAK_SPREAD = 10 * 60;
    public static final double PEAK_WARNING = 15 * 60;
    public static final double PEAK_SECONDS = 15 * 60;
    public static final double PEAK_MIN_MW = 2700;
    public static final double PEAK_MAX_MW = 3300;
    public static final double PEAK_HOT_MW = 5500;
    public static final double PEAKS_PER_BLOCK = BLOCK / PEAK_EVERY;

    public static final double CALM_RATE_COOL = 250;
    public static final double CALM_RATE_HOT = 100;
    public static final double CALM_STRESS_FULL = 60;
    public static final double PEAK_PAY = 210_000;
    public static final double PEAK_PAY_PER_100_MW = 20_000;
    public static final double SURPLUS_RATE = 25;
    public static final double ALL_AUTO_PAY = 0.4;
    public static final double BUDGET_SHARE = 0.08;
    public static final double START_BUDGET = 6000;

    public static final long GRADE_D = 150_000;
    public static final long GRADE_C = 500_000;
    public static final long GRADE_B = 650_000;
    public static final long GRADE_A = 800_000;
    public static final long GRADE_S = 1_000_000;
    public static final double PURGE_FIRST = GRADE_C;
    public static final double PURGE_DIVISOR = 8;
    public static final long KABOOM_DOLLARS = -4_000_000_000L;

    public static final double BONUS_CAP = GRADE_C / 4.0;
    public static final double STEADY_MAX = 25_000;
    public static final double STEADY_FULL_SECONDS = 3600;
    public static final double UPTIME_MAX = 15_000;
    public static final double CLEAN_BONUS = 15_000;
    public static final double CLEAN_MIN_WINDOW = BLOCK / 2;
    public static final double RIDE_EACH = 5_000;
    public static final int RIDE_LIMIT = 2;

    public static final double BLACKOUT_PER_MINUTE = 2_000;

    public static double calmRate(double stress) {
        double cool = 1 - Math.max(0, Math.min(1, stress / CALM_STRESS_FULL));
        return CALM_RATE_HOT + (CALM_RATE_COOL - CALM_RATE_HOT) * cool;
    }

    private ShiftRules() {
    }
}
