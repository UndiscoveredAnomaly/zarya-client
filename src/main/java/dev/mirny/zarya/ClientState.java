package dev.mirny.zarya;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ShutdownTimeline;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.StartupTimeline;

public final class ClientState {
    private static volatile Snapshot snapshot = Snapshot.idle();
    private static volatile long receivedNanos = System.nanoTime();

    private ClientState() {
    }

    public static Snapshot get() {
        return snapshot;
    }

    public static void set(Snapshot s) {
        snapshot = s;
        receivedNanos = System.nanoTime();
    }

    public static double sinceSnapshot() {
        return (System.nanoTime() - receivedNanos) / 1e9;
    }

    public static void reset() {
        snapshot = Snapshot.idle();
        receivedNanos = System.nanoTime();
    }

    public static float bootAge() {
        Snapshot s = snapshot;
        if (s.bootAge() < 0) return -1;
        double age = s.bootAge() + (System.nanoTime() - receivedNanos) / 1e9;
        return (float) Math.min(age, dev.mirny.zarya.common.ReactorConstants.BOOT_LENGTH);
    }

    public static double failAge() {
        Snapshot s = snapshot;
        if (s.failAge() < 0) return -1;
        double age = s.failAge() + (System.nanoTime() - receivedNanos) / 1e9;
        return Math.min(age, dev.mirny.zarya.common.ReactorConstants.FAIL_END);
    }

    public static double endAge() {
        Snapshot s = snapshot;
        if (s.endAge() < 0) return -1;
        return s.endAge() + (System.nanoTime() - receivedNanos) / 1e9;
    }

    public static double bsodAge() {
        Snapshot s = snapshot;
        if (s.bsodAge() < 0) return -1;
        return s.bsodAge() + (System.nanoTime() - receivedNanos) / 1e9;
    }

    public static double p4Clock() {
        Snapshot s = snapshot;
        double elapsed = (System.nanoTime() - receivedNanos) / 1e9;
        if (s.meltdown() == dev.mirny.zarya.common.Meltdown.P4.ordinal()) return s.bsodAge() + elapsed;
        if (s.meltdown() == dev.mirny.zarya.common.Meltdown.P3.ordinal()) {
            boolean running = s.outcome() == dev.mirny.zarya.common.Outcome.NONE.ordinal();
            return -Math.max(0, s.stageTimer() - (running ? elapsed : 0));
        }
        return Double.NEGATIVE_INFINITY;
    }

    public static double startupAgeRaw() {
        Snapshot s = snapshot;
        if (s.startupAge() < 0) return -1;
        return s.startupAge() + (System.nanoTime() - receivedNanos) / 1e9;
    }

    private static volatile double startupOffset;

    public static void syncStartupToMusic() {
        startupOffset = Math.max(0, startupAgeRaw());
    }

    public static double startupAge() {
        double raw = startupAgeRaw();
        if (raw < 0) {
            startupOffset = 0;
            return -1;
        }
        return Math.min(dev.mirny.zarya.common.StartupTimeline.LENGTH, Math.max(0, raw - startupOffset));
    }

    public static double shutdownAge() {
        Snapshot s = snapshot;
        if (s.shutdownAge() < 0) return -1;
        return Math.min(dev.mirny.zarya.common.ShutdownTimeline.LENGTH, s.shutdownAge() + (System.nanoTime() - receivedNanos) / 1e9);
    }

    public static double purgeAge() {
        Snapshot s = snapshot;
        if (s.purgeAge() < 0) return -1;
        return Math.min(dev.mirny.zarya.common.PurgeTimeline.LENGTH, s.purgeAge() + (System.nanoTime() - receivedNanos) / 1e9);
    }

    private static double shownCountdown = Double.MAX_VALUE;

    public static double countdown() {
        Snapshot s = snapshot;
        double left = s.stageTimer();
        if (s.outcome() == dev.mirny.zarya.common.Outcome.NONE.ordinal() && s.meltdown() != 0) {
            left -= (System.nanoTime() - receivedNanos) / 1e9;
        }
        left = Math.max(0, left);
        if (left > shownCountdown && left - shownCountdown < 0.35) left = shownCountdown;
        shownCountdown = left;
        return left;
    }
}
