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
        return v < 0.7 ? Op.OK : v < 0.9 ? Op.WARN : Op.AL;
    }

    static final float SCALE = 2.5F;

    private static void statistics(Canvas raw, Snapshot s, float time, long pos) {
        double seed = RackFire.unit(pos, 20) * 100;
        double load = load(s);
        Canvas c = Op.hi(raw, SCALE);
        float w = W * SCALE;
        float h = H * SCALE;
        c.layer(0);
        c.rect(0, 0, w, h, Op.BG);
        String node = String.format(Locale.ROOT, "NODE %02d", 1 + (int) (RackFire.unit(pos, 21) * 30));
        c.rect(0, 0, w, 34, Op.HDR);
        Op.hline(c, 0, w, 34, 1.5F, Op.LINE);
        Op.t(c, "DATUM MAINFRAME", 10, 25, 24, Op.TX);
        Op.tr(c, node, w - 10, 24, 19, Op.DIM2);
        float fy = h - 24;
        c.rect(0, fy, w, 24, Op.HDR);
        Op.hline(c, 0, w, fy, 1.5F, Op.LINE);
        String line = log(s, (long) Math.floor(time / 2.4), pos);
        Op.t(c, line, 8, h - 6, Op.fit(c, line, 18, w - 16), Op.TX);
        double[] value = {
                clamp(load + 0.08 * wobble(time, seed, 0.9)),
                clamp(0.38 + 0.4 * load + 0.03 * wobble(time, seed + 3, 0.2)),
                clamp(0.62 + 0.02 * wobble(time, seed + 5, 0.05)),
                clamp(0.2 + 0.6 * load + 0.1 * wobble(time, seed + 7, 1.3)),
                clamp(0.25 + 0.5 * load + 0.1 * wobble(time, seed + 9, 1.1))};
        String[] label = {"CPU", "MEMORY", "STORAGE", "I/O", "NETWORK"};
        float y = 39;
        float lh = fy - 5 - y;
        float lw = 262;
        Op.blk(c, 6, y, lw, lh, "NODE LOAD", 19);
        for (int i = 0; i < 5; i++) {
            float base = 89 + i * 34;
            Op.t(c, label[i], 13, base, 19, Op.TX);
            Op.tr(c, Math.round(value[i] * 100) + "%", 146, base + 1, 22, Op.FV);
            Op.lbar(c, 152, base - 14, lw - 152, 16, value[i], levelColor(value[i]), -1, 12);
        }
        String[] name = {"RCMS", "POWER", "DATUM", "AEAS", "REACTOR", "UPTIME"};
        String[] state = {s.rcmsLinked() ? "CONNECTED" : "SEVERED", power(s), "ONLINE", "STANDBY", reactor(s), uptime(time, pos)};
        boolean blink = ((long) (time * 3) & 1) == 0;
        int[] colour = {s.rcmsLinked() ? Op.OK : (blink ? Op.AL : Op.DIM), FacilityScreen.op(DressingScreens.powerColor(s)), Op.OK,
                Op.DIM2, reactorColor(s), Op.TX};
        float rx = 6 + lw + 6;
        float rw = w - 6 - rx;
        Op.blk(c, rx, y, rw, lh, "LINKS", 19);
        for (int i = 0; i < 6; i++) {
            Op.row(c, rx + 8, 92 + i * 28, rw - 16, name[i], state[i], colour[i], 20, Op.lamp(colour[i]));
        }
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
        if (s.meltdown() != Meltdown.NONE.ordinal()) return Op.AL;
        return s.mode() == Mode.OFFLINE.ordinal() ? Op.DIM2 : Op.OK;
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
