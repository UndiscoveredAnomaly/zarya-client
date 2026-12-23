package dev.mirny.zarya.common;

public final class EvacTiming {
    public static final int DEFAULT_MINUTES = 20;
    public static final int MINIMUM_MINUTES = 8;

    private EvacTiming() {
    }

    public static int minutes(AlertCode code) {
        return switch (code) {
            case GREEN -> DEFAULT_MINUTES;
            case BLUE -> 18;
            case AMBER -> 15;
            case RED -> 12;
            case DELTA, GAMMA, EPSILON, OMEGA, ALPHA -> MINIMUM_MINUTES;
        };
    }

    public static double seconds(AlertCode code) {
        return minutes(code) * 60.0;
    }
}
