package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;

public final class ShockwaveTriggers {
    private static final double FRESH = 3;

    private static boolean wasP1;
    private static double lastPurgeAge = -1;

    private ShockwaveTriggers() {
    }

    public static void tick() {
        Snapshot s = ClientState.get();

        boolean p1 = s.meltdown() == Meltdown.P1.ordinal();
        if (p1 && !wasP1 && s.stageTimer() >= ReactorConstants.P1_LENGTH - FRESH) fire(ShockwaveSettings.Trigger.P1);
        wasP1 = p1;

        double age = ClientState.purgeAge();
        boolean blown = s.outcome() == Outcome.KABOOM.ordinal();
        if (!blown && lastPurgeAge >= 0 && lastPurgeAge < PurgeTimeline.SHUTDOWN_AT && age >= PurgeTimeline.SHUTDOWN_AT
                && age < PurgeTimeline.SHUTDOWN_AT + FRESH) {
            fire(ShockwaveSettings.Trigger.PURGE);
        }
        lastPurgeAge = age;
    }

    private static void fire(ShockwaveSettings.Trigger trigger) {
        if (ShockwaveSettings.on(trigger)) Shockwaves.trigger();
    }

    public static void reset() {
        wasP1 = false;
        lastPurgeAge = -1;
    }
}
