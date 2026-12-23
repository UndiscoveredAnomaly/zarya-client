package dev.mirny.zarya.common;

import java.util.Locale;

public enum NukeScreen {
    LOCKED, INPUT, ERROR, READY, ARMED, ARMED_NO_DISK, DISARM_LOCKED, DEPLOYED, DEAD;

    public String top() {
        return switch (this) {
            case LOCKED, ARMED_NO_DISK -> "DEVICE LOCKED";
            case INPUT, ERROR -> "INPUT CODE";
            case READY -> "DEVICE READY";
            case ARMED -> "DEVICE ARMED";
            case DISARM_LOCKED -> "DISARM LOCKED";
            case DEPLOYED -> "DEVICE DEPLOYED";
            case DEAD -> "";
        };
    }

    public String bottom(int digits, double left) {
        return switch (this) {
            case LOCKED -> "AWAIT DISK";
            case INPUT -> "CODE: " + "*".repeat(digits) + "-".repeat(Math.max(0, NukeView.CODE_LENGTH - digits));
            case ERROR -> "CODE: ERROR";
            case READY, ARMED, ARMED_NO_DISK, DISARM_LOCKED -> "TIME: " + clock(left);
            case DEPLOYED -> "THANK YOU";
            case DEAD -> "";
        };
    }

    public static String clock(double seconds) {
        int whole = (int) Math.ceil(Math.max(0, seconds) - 1e-6);
        return String.format(Locale.ROOT, "%d:%02d", whole / 60, whole % 60);
    }
}
