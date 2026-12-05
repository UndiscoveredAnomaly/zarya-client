package dev.mirny.zarya.common;

import dev.mirny.zarya.common.ReactorConstants;

public final class ShutdownTimeline {
    public static final int PENDING = 0;
    public static final int DISENGAGED = 1;
    public static final int FAILED = 2;

    public static final double DISENGAGE_AT = 70;
    public static final double COUNTDOWN_FROM = 15;

    public static final double CORE_OUT_AT = DISENGAGE_AT + 15;
    public static final double END_AT = DISENGAGE_AT + 20;
    public static final double OUTRO_AT = DISENGAGE_AT + 18;
    public static final double LENGTH = DISENGAGE_AT + 90;

    public static final double FAIL_SAY_AT = DISENGAGE_AT + 2.5;
    public static final double WHITE_AT = DISENGAGE_AT + 4;
    public static final double REBOOT_AT = WHITE_AT + ReactorConstants.FAIL_WHITE_HOLD + ReactorConstants.FAIL_FADE;
    public static final double CLOCK_END_AT = REBOOT_AT + ReactorConstants.BOOT_LENGTH;

    public static final double[] STEP_AT = {10, 22, 34, 46};
    public static final String[] STEP_NAMES = {"FUEL FEED ISOLATED", "COOLANT LOOP AT MAXIMUM FLOW",
            "EXHAUST VENTS OPEN", "CBL DISENGAGE ARMED"};

    private ShutdownTimeline() {
    }

    public static double untilDisengage(double age) {
        return Math.max(0, DISENGAGE_AT - age);
    }

    public static int stepsDone(double age) {
        int n = 0;
        for (double at : STEP_AT) if (age >= at) n++;
        return n;
    }

    public static double flashAlpha(double age) {
        return ReactorConstants.flashAlpha(age - WHITE_AT + ReactorConstants.FAIL_FLASH_AT);
    }

    public static double coreDim(double age, int result) {
        if (result != DISENGAGED || age < DISENGAGE_AT) return 1;
        double u = Math.max(0, Math.min(1, (age - DISENGAGE_AT) / (CORE_OUT_AT - DISENGAGE_AT)));
        double eased = u * u * (3 - 2 * u);
        return 1 - eased;
    }
}
