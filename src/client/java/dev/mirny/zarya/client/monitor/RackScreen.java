package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.client.RackFire;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class RackScreen {
    public static final int W = 200;
    public static final int H = 111;

    private static final float MARGIN = 6;
    private static final float TEXT = 0.7F;
    private static final float ROW = 11;

    private RackScreen() {
    }

    public static void draw(Canvas c, Snapshot s, float time, double bsodAge, long pos) {
        draw(c, s, time, -1, bsodAge, pos);
    }

    public static void draw(Canvas c, Snapshot s, float time, float bootAge, double bsodAge, long pos) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) {
            c.layer(0);
            c.rect(0, 0, W, H, OFF);
            return;
        }
        if (MainframeReboot.active(s, bootAge)) {
            MainframeReboot.draw(c, s, bootAge, W, H, 0.6F);
            return;
        }
        if (s.meltdown() == Meltdown.P4.ordinal() && bsodAge >= 0
                && RackBsod.frame(pos, bsodAge) != MonitorBsod.Frame.EMERGENCY) {
            RackBsod.draw(c, pos, W, H, bsodAge);
            return;
        }
        statistics(c, s, time, pos);
    }

    static double load(Snapshot s) {
        int meltdown = s.meltdown();
        if (meltdown == Meltdown.P1.ordinal()) return 0.72;
        if (meltdown == Meltdown.P2.ordinal()) return 0.82;
        if (meltdown == Meltdown.P3.ordinal()) return 0.91;
        if (meltdown == Meltdown.P4.ordinal()) return 0.98;
        if (s.mode() == Mode.OFFLINE.ordinal()) return 0.14;
        return 0.30 + 0.30 * Math.max(0, Math.min(1, s.stress() / 100));
    }

    static double wobble(double time, double seed, double rate) {
        return 0.6 * Math.sin(time * rate + seed) + 0.4 * Math.sin(time * rate * 2.7 + seed * 1.9);
    }

    private static double clamp(double v) {
        return Math.max(0.02, Math.min(0.99, v));
    }

    private static int levelColor(double v) {
        return v < 0.7 ? GREEN : v < 0.9 ? AMBER : RED;
    }

    private static void statistics(Canvas c, Snapshot s, float time, long pos) {
        double seed = RackFire.unit(pos, 20) * 100;
        double load = load(s);
        c.layer(0);
        c.rect(0, 0, W, H, BG);

        c.text("DATUM MAINFRAME", MARGIN, 5, 0.9F, CYAN);
        c.textRight(String.format(Locale.ROOT, "NODE %02d", 1 + (int) (RackFire.unit(pos, 21) * 30)), W - MARGIN, 6, TEXT, GREY);
        c.rect(MARGIN, 15, W - 2 * MARGIN, 1, DIM);

        double[] value = {
                clamp(load + 0.08 * wobble(time, seed, 0.9)),
                clamp(0.38 + 0.4 * load + 0.03 * wobble(time, seed + 3, 0.2)),
                clamp(0.62 + 0.02 * wobble(time, seed + 5, 0.05)),
                clamp(0.2 + 0.6 * load + 0.1 * wobble(time, seed + 7, 1.3)),
                clamp(0.25 + 0.5 * load + 0.1 * wobble(time, seed + 9, 1.1))};
        String[] label = {"CPU", "MEMORY", "STORAGE", "I/O", "NETWORK"};
        for (int i = 0; i < value.length; i++) {
            float y = 21 + i * ROW;
            c.text(label[i], MARGIN, y, TEXT, GREY);
            bar(c, 38, y + 0.5F, 46, 6, value[i], levelColor(value[i]));
            c.textRight(String.format(Locale.ROOT, "%3d%%", Math.round(value[i] * 100)), 110, y, TEXT, WHITE);
        }

        c.text("CORES", MARGIN, 79, TEXT, GREY);
        for (int i = 0; i < 8; i++) {
            double v = clamp(load + 0.15 * wobble(time, seed + i * 1.7, 0.8 + i * 0.07));
            float x = 38 + i * 9;
            c.rect(x, 78, 6, 12, 0xFF04080D);
            float h = (float) (12 * v);
            c.rect(x, 90 - h, 6, h, levelColor(v));
        }

        String[] name = {"RCMS", "POWER", "DATUM", "AEAS", "REACTOR"};
        String[] state = {s.rcmsLinked() ? "CONNECTED" : "SEVERED", power(s), "ONLINE", "STANDBY", reactor(s)};
        boolean blink = ((long) (time * 3) & 1) == 0;
        int[] colour = {s.rcmsLinked() ? GREEN : (blink ? RED : DIM), DressingScreens.powerColor(s), GREEN, GREY, reactorColor(s)};
        for (int i = 0; i < name.length; i++) {
            float y = 21 + i * ROW;
            c.text(name[i], 120, y, TEXT, GREY);
            c.textRight(state[i], W - MARGIN, y, TEXT, colour[i]);
        }
        c.text("UPTIME", 120, 79, TEXT, GREY);
        c.textRight(uptime(time, pos), W - MARGIN, 79, TEXT, WHITE);

        c.rect(MARGIN, 94, W - 2 * MARGIN, 1, DIM);
        for (int i = 0; i < 2; i++) {
            long n = (long) Math.floor(time / 2.4) - i;
            c.text(log(s, n, pos), MARGIN, 97 + i * 6.5F, 0.6F, i == 0 ? GREY : DIM);
        }
    }

    private static void bar(Canvas c, float x, float y, float w, float h, double fraction, int color) {
        c.rect(x, y, w, h, 0xFF04080D);
        c.rect(x, y, (float) (w * fraction), h, color);
    }

    private static String power(Snapshot s) {
        return s.powerSource();
    }

    private static String reactor(Snapshot s) {
        if (s.meltdown() != Meltdown.NONE.ordinal()) return "EMERGENCY";
        return switch (Mode.values()[Math.max(0, Math.min(Mode.values().length - 1, s.mode()))]) {
            case OFFLINE -> "OFFLINE";
            case STARTUP -> "STARTING";
            default -> "RUNNING";
        };
    }

    private static int reactorColor(Snapshot s) {
        if (s.meltdown() != Meltdown.NONE.ordinal()) return RED;
        return s.mode() == Mode.OFFLINE.ordinal() ? GREY : GREEN;
    }

    static String uptime(float time, long pos) {
        long total = (long) time + (long) (RackFire.unit(pos, 22) * 400000);
        return String.format(Locale.ROOT, "%dd %02d:%02d:%02d", total / 86400, total / 3600 % 24, total / 60 % 60, total % 60);
    }

    static String log(Snapshot s, long n, long pos) {
        int h = (int) (RackFire.unit(pos ^ n * 31, 23) * 1_000_000);
        if (!s.rcmsLinked() && n % 3 == 0) return "RCMS LINK LOST. RETRYING...";
        String[] lines = {
                "SYNC REACTOR CORE MANAGEMENT SYSTEM OK",
                String.format(Locale.ROOT, "CHECKSUM 0x%04X VERIFIED", h & 0xFFFF),
                "CBL TELEMETRY 8/8 RECEIVED",
                "MRSA STRESS FEED NOMINAL",
                String.format(Locale.ROOT, "ARCHIVE WRITE %d.%d MB", h % 90 + 1, h / 7 % 10),
                "DATUM HEARTBEAT ACKNOWLEDGED",
                "AEAS SELF TEST PASSED"};
        return lines[(int) Math.floorMod(n + h % 3, (long) lines.length)];
    }
}
