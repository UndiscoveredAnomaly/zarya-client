package dev.mirny.zarya.common;

import dev.mirny.zarya.common.ReactorConstants;

public final class EvacScript {
    private EvacScript() {
    }

    public static final double ARRIVE_AT = 12;
    public static final double DOORS_OPEN_AT = 20;
    public static final double DEPART_AT = ReactorConstants.P2_LENGTH + ReactorConstants.P3_LENGTH / 2;
    public static final double DOORS_CLOSE_AT = DEPART_AT - 6.5;
    public static final double[] CALLS = {60, 30, 10};
    public static final double[] LONG_CALLS = {600, 300, 120};
    public static final double DOORS_CLOSE_BEFORE = 6.5;

    public static double doorsClose(double departAt) {
        return departAt - DOORS_CLOSE_BEFORE;
    }
}
