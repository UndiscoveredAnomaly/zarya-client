package dev.mirny.zarya.client;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.StartupTimeline;

public final class ReactorHumLook {
    public static final float BASE_VOLUME = 0.5F;
    public static final float BASE_PITCH = 1.0F;
    public static final float STEP = 0.1F;

    private ReactorHumLook() {
    }

    public static int steps(Snapshot s) {
        if (s.meltdown() != Meltdown.NONE.ordinal()) return s.meltdown() + 1;
        return s.codeYellow() ? 1 : 0;
    }

    public static float volume(int steps) {
        return Math.min(1F, BASE_VOLUME + STEP * steps);
    }

    public static float pitch(int steps) {
        return BASE_PITCH + STEP * steps;
    }

    public static boolean audible(Snapshot s, double startupAge, double p4Clock) {
        if (!s.ambienceOn()) return false;
        boolean melting = s.meltdown() != Meltdown.NONE.ordinal();
        if (!melting && s.mode() == Mode.STARTUP.ordinal() && !StartupTimeline.coreLit(startupAge)) return false;
        return !(s.meltdown() == Meltdown.P4.ordinal() && p4Clock >= ReactorConstants.P4_COLLAPSE_AT);
    }
}
