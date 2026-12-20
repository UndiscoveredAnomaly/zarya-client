package dev.mirny.zarya.common;

public final class ShiftRules {
    public static final double LENGTH = 2 * 60 * 60;
    public static final double QUOTA_MWH = 2750;
    public static final double MIN_PERIOD = 8 * 60;
    public static final double MAX_PERIOD = 20 * 60;
    public static final double[] WARN_AT = {30 * 60, 10 * 60, 5 * 60};

    public static final double RATE_PER_MWH = 200;
    public static final double SURPLUS_CAP = 1.25;
    public static final double BUDGET_SHARE = 0.1;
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
    public static final double RESPONSE_MAX = 15_000;
    public static final double RESPONSE_CAP_SECONDS = 120;
    public static final double UPTIME_MAX = 15_000;
    public static final double CLEAN_BONUS = 15_000;
    public static final double CLEAN_MIN_WINDOW = LENGTH / 2;
    public static final double STRESS_MAX = 15_000;
    public static final double STRESS_ZERO_AT = 60;
    public static final double RIDE_EACH = 5_000;
    public static final int RIDE_LIMIT = 2;

    public static final double CBL_TRIP_PENALTY = 5_000;
    public static final double RAIL_OVERLOAD_PENALTY = 5_000;
    public static final double BLACKOUT_PER_MINUTE = 2_000;

    private ShiftRules() {
    }
}
