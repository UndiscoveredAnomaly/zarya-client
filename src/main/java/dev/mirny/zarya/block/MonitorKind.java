package dev.mirny.zarya.block;

public enum MonitorKind {
    CENTRAL("monitor_central", "Main Reactor Monitor"),
    CBL_1_4("monitor_cbl_1_4", "CBL-1 to CBL-4 Monitor"),
    CBL_5_8("monitor_cbl_5_8", "CBL-5 to CBL-8 Monitor"),
    COOLING("monitor_cooling", "Cooling Systems Monitor"),
    AUXILIARY("monitor_auxiliary", "Auxiliary Systems Monitor");

    public static final int COLS = 5;
    public static final int ROWS = 3;
    public static final double TILT_DEGREES = 12;
    public static final double BEZEL = 0.0625;
    public static final int UNITS_PER_BLOCK = 128;

    private final String blockId;
    private final String displayName;

    MonitorKind(String blockId, String displayName) {
        this.blockId = blockId;
        this.displayName = displayName;
    }

    public String blockId() {
        return blockId;
    }

    public String displayName() {
        return displayName;
    }
}
