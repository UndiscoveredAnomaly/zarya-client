package dev.mirny.zarya.block;

public enum MonitorKind {
    CENTRAL("monitor_central", "Main Reactor Monitor"),
    CBL_1_4("monitor_cbl_1_4", "CBL-1 to CBL-4 Monitor"),
    CBL_5_8("monitor_cbl_5_8", "CBL-5 to CBL-8 Monitor"),
    COOLING("monitor_cooling", "Cooling Systems Monitor"),
    AUXILIARY("monitor_auxiliary", "Auxiliary Systems Monitor"),
    SHIFT_STATUS("monitor_shift_status", "Shift Status Monitor"),
    UPGRADE_SHOP("monitor_upgrade_shop", "Upgrade Shop Monitor"),
    FACILITY_STATUS("monitor_facility_status", "Facility Status Monitor");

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

    public boolean admin() {
        return this == SHIFT_STATUS || this == UPGRADE_SHOP || this == FACILITY_STATUS;
    }

    public String displayName() {
        return displayName;
    }
}
