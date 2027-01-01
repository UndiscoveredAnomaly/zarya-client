package dev.mirny.zarya.common;

public final class MassCause {
    public static final int NONE = 0;
    public static final int WARMING = 1;
    public static final int PLASMA = 2;
    public static final int MAGNETS = 3;
    public static final int WALL = 4;
    public static final int SYNC = 5;
    public static final int GRID = 6;
    public static final int MANUAL = 7;
    public static final int VIBRATION = 8;
    public static final int OVERSPEED = 9;

    private MassCause() {
    }

    public static String said(int cause) {
        return switch (cause) {
            case WARMING -> "LINING HEATUP RATE HI-HI";
            case PLASMA -> "PLASMA TEMPERATURE HI-HI";
            case MAGNETS -> "MAGNET FIELD LOSS";
            case WALL -> "WALL TEMPERATURE HI-HI";
            case SYNC -> "SYNC CHECK FAILURE";
            case GRID -> "LOSS OF OFFSITE POWER";
            case MANUAL -> "MANUAL";
            case VIBRATION -> "VIBRATION HI-HI";
            case OVERSPEED -> "OVERSPEED";
            default -> "UNKNOWN";
        };
    }
}
