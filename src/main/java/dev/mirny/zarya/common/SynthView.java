package dev.mirny.zarya.common;

public record SynthView(int stage, double stageTime, double door, boolean qcc, boolean qpu, int power, boolean powered,
                        boolean occupied, int layers, double pass, double ringY, double flaps, double tilt, double heat,
                        boolean overheat, boolean dwelling, double needle, double window, int flash, double flashAge,
                        long filled, long red, int cursor, double temp, double target, double band, double soak,
                        boolean vented, double gas, boolean quenchReady, boolean quenchA, boolean quenchB, double pulse,
                        double spread) {

    public static final int IDLE = 0;
    public static final int INTRO = 1;
    public static final int SYNTH = 2;
    public static final int LATTICE = 3;
    public static final int ANNEAL = 4;
    public static final int OUTRO = 5;
    public static final int DONE = 6;

    public static final int FLASH_NONE = 0;
    public static final int FLASH_LOCK = 1;
    public static final int FLASH_MISS = 2;
    public static final int FLASH_CLEAR = 3;
    public static final int FLASH_CRACK = 4;

    public static final double PARK_Y = 23.4;
    public static final double PRINT_LO = 39.8;
    public static final double PRINT_HI = 51.8;
    public static final double CHIP_Y = 45.8;
    public static final int LAYERS = 6;
    public static final int NOTCHES = 5;
    public static final int STALL = 6;
    public static final double PULSE_SECONDS = 6.0;

    public static final SynthView EMPTY = new SynthView(IDLE, 0, 0, false, false, 2, true, false, 0, 0, PARK_Y, 0, 0, 0,
            false, false, -1, 0, FLASH_NONE, 99, 0, 0, 0, 0, 0, 0, 0, false, 0, false, false, false, 0, 0);

    public boolean stalled() {
        return stage == LATTICE && SynthNet.count(red) >= STALL;
    }

    public boolean running() {
        return stage >= INTRO && stage <= OUTRO;
    }

    public double stairs() {
        return Math.max(0, Math.min(1, door * 2));
    }

    public double doorway() {
        return Math.max(0, Math.min(1, door * 2 - 1));
    }

    public int ringMode() {
        return switch (stage) {
            case SYNTH -> 1;
            case LATTICE -> 2;
            case ANNEAL -> vented ? 0 : 3;
            case INTRO -> 1;
            default -> 0;
        };
    }
}
