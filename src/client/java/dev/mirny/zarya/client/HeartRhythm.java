package dev.mirny.zarya.client;

import dev.mirny.zarya.common.BodyVitals;

record HeartRhythm(Kind kind, double beat, double strength, int colour, double flashes) {
    enum Kind {
        BEAT, V_TACH, V_FIB, FLAT
    }

    static final int GREEN = 0xFF35D84A;
    static final int LIME = 0xFFA6D83A;
    static final int YELLOW = 0xFFFFCC33;
    static final int ORANGE = 0xFFFF9933;
    static final int RED = 0xFFFF3333;
    private static final int[] COLOURS = {GREEN, LIME, YELLOW, ORANGE, RED};
    private static final double[] BEATS = {1.05, 0.92, 0.78, 0.64, 0.52};
    private static final double[] STRAIN = {0, 0.15, 0.35, 0.6, 0.8};
    private static final double SLOW = 1;
    private static final double FAST = 2.6;
    private static final double HARD_CRIT = -30;
    private static final double DEATH = -100;
    private static final double WEAKEST = 0.35;

    static HeartRhythm of(double health, String state, boolean stopped) {
        if (stopped || state.equals(BodyVitals.DEAD)) return new HeartRhythm(Kind.FLAT, 1, 0, RED, SLOW);
        if (state.equals("hard_crit")) {
            double gone = Math.max(0, Math.min(1, (HARD_CRIT - health) / (HARD_CRIT - DEATH)));
            return new HeartRhythm(Kind.V_FIB, 1, 1 - gone * (1 - WEAKEST), RED, FAST);
        }
        if (state.equals("soft_crit")) return new HeartRhythm(Kind.V_TACH, 0.4, 1, RED, SLOW);
        int step = Math.max(0, Math.min(COLOURS.length - 1, COLOURS.length - (int) Math.ceil(health / BodyVitals.MAX_HEALTH * COLOURS.length)));
        return new HeartRhythm(Kind.BEAT, BEATS[step], STRAIN[step], COLOURS[step], 0);
    }

    boolean lit(double seconds) {
        return flashes > 0 && Math.sin(seconds * flashes * Math.PI * 2) > -0.1;
    }

    double at(double phase, double t) {
        return switch (kind) {
            case FLAT -> 0;
            case V_FIB -> fibrillation(t);
            case V_TACH -> 1 + (phase < 0.42 ? -4.6 + 9.4 * Math.sin(phase / 0.42 * Math.PI / 2) : 4.8 - 9.4 * Math.pow((phase - 0.42) / 0.58, 1.25));
            case BEAT -> bump(phase, 0.18, 0.09, 1.4) - bump(phase, 0.31, 0.05, 1.4) + bump(phase, 0.4, 0.075, 7) - bump(phase, 0.5, 0.07, 3.4)
                    + bump(phase, 0.6, 0.06, 4.5 * strength) + bump(phase, 0.76, 0.1, 1.8);
        };
    }

    private double fibrillation(double t) {
        double swell = 0.62 + 0.38 * Math.sin(t * 2.9 + 0.6) * Math.cos(t * 1.7);
        double drift = t * 31 + 2.1 * Math.sin(t * 4.3) + 1.3 * Math.sin(t * 7.9 + 1);
        return 1 + strength * swell * (3.7 * Math.sin(drift) + 1.6 * Math.sin(t * 19.7 + 2 * Math.sin(t * 3.1)) + 0.9 * Math.sin(t * 47));
    }

    private static double bump(double phase, double centre, double width, double height) {
        double off = Math.abs(phase - centre) / width;
        return off < 1 ? height * (1 - off) : 0;
    }
}
