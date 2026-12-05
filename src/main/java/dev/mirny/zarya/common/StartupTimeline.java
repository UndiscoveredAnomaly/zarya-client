package dev.mirny.zarya.common;

import dev.mirny.zarya.common.ReactorConstants;

public final class StartupTimeline {
    public static final double LENGTH = 120.0;

    public static final double CHARGE_AT = 52.0;
    public static final double IGNITE_AT = 80.0;
    public static final double BEAM_TRAVEL = 0.9;
    public static final double FIRE_AT = IGNITE_AT - BEAM_TRAVEL;
    public static final double HEAT_UP = 15;
    public static final double HOT_AT = FIRE_AT + HEAT_UP;

    public static final double MRSA_AT = 85.0;
    public static final double CONTAINED_AT = MRSA_AT + 3.0;
    public static final double PEAK_AT = 100;

    public static final double RAIL_FIRST_AT = 105;
    public static final double RAIL_SECOND_AT = 109;
    public static final double POWER_FULL_AT = 118;

    public static final double MAX_STRESS = 58;

    private static final double[] KEY_AGE = {0, FIRE_AT, IGNITE_AT, HOT_AT, PEAK_AT, 110, LENGTH};
    private static final double[] KEY_TEMP = {-1, -1, 2500, 7200, 8600, 6600, 5000};

    public static final double BLOOM_MAX = 4.0;
    private static final double CHARGE_BLOOM = 1.8;

    private StartupTimeline() {
    }

    public static double fireAt(int i) {
        return FIRE_AT;
    }

    public static int lasersFired(double age) {
        return age >= FIRE_AT ? ReactorConstants.CBLS : 0;
    }

    public static double charge(int i, double age) {
        return Math.max(0, Math.min(1, (age - CHARGE_AT) / (fireAt(i) - CHARGE_AT)));
    }

    public static double mrsaAt(int array) {
        return MRSA_AT;
    }

    public static int mrsaOnline(double age) {
        return age >= MRSA_AT ? ReactorConstants.MRSA_ARRAYS : 0;
    }

    public static double temp(double age, double from) {
        int n = KEY_AGE.length;
        double[] v = new double[n];
        for (int i = 0; i < n; i++) v[i] = KEY_TEMP[i] < 0 ? from : KEY_TEMP[i];
        if (age <= KEY_AGE[0]) return v[0];
        if (age >= KEY_AGE[n - 1]) return v[n - 1];
        double[] d = new double[n - 1];
        for (int i = 0; i < n - 1; i++) d[i] = (v[i + 1] - v[i]) / (KEY_AGE[i + 1] - KEY_AGE[i]);
        double[] m = new double[n];
        for (int i = 1; i < n - 1; i++) {
            if (d[i - 1] * d[i] <= 0) {
                m[i] = 0;
            } else {
                double h0 = KEY_AGE[i] - KEY_AGE[i - 1];
                double h1 = KEY_AGE[i + 1] - KEY_AGE[i];
                double w1 = 2 * h1 + h0;
                double w2 = h1 + 2 * h0;
                m[i] = (w1 + w2) / (w1 / d[i - 1] + w2 / d[i]);
            }
        }
        int k = 0;
        while (age > KEY_AGE[k + 1]) k++;
        double h = KEY_AGE[k + 1] - KEY_AGE[k];
        double t = (age - KEY_AGE[k]) / h;
        double t2 = t * t;
        double t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * v[k] + (t3 - 2 * t2 + t) * h * m[k] + (-2 * t3 + 3 * t2) * v[k + 1] + (t3 - t2) * h * m[k + 1];
    }

    public static boolean coreLit(double age) {
        return age >= IGNITE_AT;
    }

    private static double smooth(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    public static double bloom(double age) {
        if (age < CHARGE_AT) return 1;
        if (age < FIRE_AT) return 1 + (CHARGE_BLOOM - 1) * smooth((age - CHARGE_AT) / (FIRE_AT - CHARGE_AT));
        if (age < IGNITE_AT) return CHARGE_BLOOM + (BLOOM_MAX - CHARGE_BLOOM) * smooth((age - FIRE_AT) / BEAM_TRAVEL);
        return 1 + (BLOOM_MAX - 1) * (1 - smooth((age - PEAK_AT) / (LENGTH - PEAK_AT)));
    }

    public static double power(double age) {
        return smooth((age - RAIL_FIRST_AT) / (POWER_FULL_AT - RAIL_FIRST_AT));
    }

}
