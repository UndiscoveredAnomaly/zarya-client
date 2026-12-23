package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;

public record NukeView(int screen, int digits, double left, double armedFor, double boot, boolean diskIn, boolean codeOk, boolean armed,
                       boolean coverOff, boolean blast, long flips, int pressed, int presses) {
    public static final int CODE_LENGTH = 5;
    public static final double ARM_TIME = 233;
    public static final double LOCK_AT = 30;
    public static final double BOOT_TIME = 8;
    public static final List<String> CONTROLS = controls();

    public static final NukeView EMPTY = new NukeView(0, 0, ARM_TIME, 0, 0, false, false, false, false, false, 0, -1, 0);

    public NukeScreen face() {
        NukeScreen[] all = NukeScreen.values();
        return screen < 0 || screen >= all.length ? NukeScreen.LOCKED : all[screen];
    }

    private static List<String> controls() {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < 10; i++) out.add("key_" + i);
        out.addAll(List.of("key_clear", "key_enter", "arm_button", "disarm_button", "eject_button", "service_mushroom"));
        for (int i = 1; i <= 8; i++) out.add("service_switch_" + i);
        for (int i = 1; i <= 4; i++) out.add("service_knob_" + i);
        for (int i = 1; i <= 12; i++) out.add("service_button_" + i);
        for (int i = 1; i <= 5; i++) out.add("service_breaker_handle_" + i);
        return List.copyOf(out);
    }
}
