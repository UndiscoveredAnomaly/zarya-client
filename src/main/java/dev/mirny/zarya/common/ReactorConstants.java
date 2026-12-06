package dev.mirny.zarya.common;

public final class ReactorConstants {
    public static final int VENTS = 6;
    public static final int CBLS = 8;
    public static final int PUMPS = 3;
    public static final int RESERVOIR_PUMPS = 3;
    public static final double RESERVOIR_LOW = 25;
    public static final double RESERVOIR_PUMP_SPOOL = 5;
    public static final int MASS_RAILS = 2;
    public static final double MASS_START_LEVEL = 50;
    public static final double MASS_WARN = 80;
    public static final int GENERATORS = 2;
    public static final double GEN_SPOOL_UP = 8;
    public static final double GEN_SPOOL_DOWN = 5;
    public static final double GEN_READY = 0.95;
    public static final double VENT_SPOOL_UP = 10;
    public static final double VENT_SPOOL_DOWN = 6;
    public static final double AMBIENT = 300;
    public static final double SEALED_PRESSURE = 2000;
    public static final double STALL_PRESSURE = 1500;
    public static final double PURGE_COOLDOWN = 30;
    public static final double P1_LENGTH = 228.4;
    public static final double P2_LENGTH = 109.1;
    public static final double P3_LENGTH = 250.7;
    public static final double P4_LENGTH = 175.0;
    public static final double P4_COLLAPSE_AT = 72.5;
    public static final double P4_GENERATORS_FAIL_AT = 40;
    public static final double P4_LOCKDOWN_AT = 44;
    public static final double BOOT_LENGTH = 7.52;
    public static final double MELTDOWN_INTEGRITY = 20;
    public static final double FAIL_FLASH_AT = 5.0;
    public static final double FAIL_WHITE_HOLD = 1.5;
    public static final double FAIL_FADE = 3.0;
    public static final double FAIL_REBOOT_AT = FAIL_FLASH_AT + FAIL_WHITE_HOLD + FAIL_FADE;
    public static final double FAIL_DANGER_AT = FAIL_REBOOT_AT + BOOT_LENGTH + 0.5;
    public static final double FAIL_CODE_RED_AT = FAIL_DANGER_AT + 1.5;
    public static final double FAIL_END = FAIL_CODE_RED_AT + 2.0;
    public static final double BSOD_SETTLE = 0.35;
    public static final double POWER_SCALE = 20;
    public static final double MAX_OUTPUT_MW = 175 * POWER_SCALE;
    public static final double OC_OUTPUT = 1.0;
    public static final double OC_FUEL = 0.75;
    public static final double OC_PRESSURE = 0.5;
    public static final double OC_STRESS_SHIFT = 500;
    public static final double STRESS_FROM = 100;
    public static final double STRESS_ERR = 1000;
    public static final int FUEL_PORTS = CBLS * 2;
    public static final int BREAKERS = 8;
    public static final int MRSA_ARRAYS = 4;
    public static final String[] BREAKER_NAMES = {"NU (North, Up)", "ND (North, Down)", "EU (East, Up)", "ED (East, Down)",
            "SU (South, Up)", "SD (South, Down)", "WU (West, Up)", "WD (West, Down)"};
    public static final String[] BREAKER_CODES = {"NU", "ND", "EU", "ED", "SU", "SD", "WU", "WD"};

    public static final double DEMAND_WINDOW_MW = 150;

    public static double flashAlpha(double age) {
        if (age < FAIL_FLASH_AT) return 0;
        double t = age - FAIL_FLASH_AT;
        if (t < 0.12) return t / 0.12;
        t -= FAIL_WHITE_HOLD;
        if (t <= 0) return 1;
        if (t >= FAIL_FADE) return 0;
        double u = 1 - t / FAIL_FADE;
        return u * u;
    }

    public static double maxOutputMw(double overclockFraction) {
        return MAX_OUTPUT_MW * (1 + OC_OUTPUT * overclockFraction);
    }

    public static double laserPercent(double level) {
        return 25 + level;
    }

    public static String portName(int port) {
        return BREAKER_CODES[port / 2] + " Fuel Cell " + (char) ('A' + port % 2);
    }

    private ReactorConstants() {
    }
}
