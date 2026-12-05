package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.Snapshot;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MainframeLive {
    public static final double MAINFRAME_DOWN_AT = 12;
    public static final double INTERLOCK_PRESSURE = 18000;
    public static final double INTERLOCK_CBL = 90;
    public static final double INTERLOCK_FUEL = 10;
    public static final int INTERLOCK_VENTS = 3;
    public static final int INTERLOCKS = 8;
    public static final String[] INTERLOCK_NAMES = {"CORE TEMPERATURE", "CHAMBER PRESSURE", "MRSA INTEGRITY", "CBL PRESSURE", "COOLANT FLOW",
            "EXHAUST VENTS", "FUEL FEED", "AUX SHIELDING"};

    private static final double P4_STARTS = (ReactorConstants.P1_LENGTH + ReactorConstants.P2_LENGTH + ReactorConstants.P3_LENGTH)
            / (ReactorConstants.P1_LENGTH + ReactorConstants.P2_LENGTH + ReactorConstants.P3_LENGTH + ReactorConstants.P4_LENGTH);

    private static final Pattern CPU = Pattern.compile("mf_cpu_(\\d)_(\\d+)");
    private static final Pattern CBL = Pattern.compile("mf_cbl_(\\d)_(pressure_(\\d+)|power_(\\d+)|trip)");
    private static final Pattern AUX = Pattern.compile("mf_aux_(mrsa_[nesw]|vent|coolant)_(ok|\\d+)");
    private static final Pattern NET = Pattern.compile("mf_net_(datum|aeas|node)_(up|warn|\\d+)");
    private static final Pattern SI = Pattern.compile("mf_si_(?:(\\d)_(ok|fault)|margin_(\\d+))");

    private MainframeLive() {
    }

    public static boolean lamp(String id, Snapshot s, double elapsed, double time) {
        Matcher m;
        if ((m = CPU.matcher(id)).matches()) {
            int n = Integer.parseInt(m.group(1)) - 1;
            return Integer.parseInt(m.group(2)) < Math.round(load(n, s, elapsed, time) * 10);
        }
        if ((m = CBL.matcher(id)).matches()) return !mainframeDown(s, elapsed) && cbl(Integer.parseInt(m.group(1)) - 1, m, s, time);
        if ((m = AUX.matcher(id)).matches()) return aux(m.group(1), m.group(2), s, elapsed);
        if ((m = NET.matcher(id)).matches()) return net(m.group(1), m.group(2), s, elapsed, time);
        if ((m = SI.matcher(id)).matches()) {
            if (m.group(3) != null) return Integer.parseInt(m.group(3)) < healthy(s, elapsed);
            if (!s.rcmsLinked() || mainframeDown(s, elapsed)) return false;
            return m.group(2).equals("ok") != fault(Integer.parseInt(m.group(1)) - 1, s);
        }
        return false;
    }

    static double p4(Snapshot s, double elapsed) {
        if (s.meltdown() != Meltdown.P4.ordinal()) return Double.NEGATIVE_INFINITY;
        return s.bsodAge() + (s.outcome() == Outcome.NONE.ordinal() ? elapsed : 0);
    }

    static boolean mainframeDown(Snapshot s, double elapsed) {
        return p4(s, elapsed) >= MAINFRAME_DOWN_AT;
    }

    static double progress(Snapshot s, double elapsed) {
        int stage = s.meltdown();
        if (stage == Meltdown.NONE.ordinal()) return 0;
        double[] length = {ReactorConstants.P1_LENGTH, ReactorConstants.P2_LENGTH, ReactorConstants.P3_LENGTH, ReactorConstants.P4_LENGTH};
        double total = 0;
        double done = 0;
        for (int i = 0; i < length.length; i++) {
            total += length[i];
            if (i < stage - 1) done += length[i];
        }
        double left = s.stageTimer() - (s.outcome() == Outcome.NONE.ordinal() ? elapsed : 0);
        done += length[stage - 1] - Math.max(0, Math.min(length[stage - 1], left));
        return Math.max(0, Math.min(1, done / total));
    }

    private static boolean blink(double time) {
        return ((long) (time * 3) & 1) == 0;
    }

    static double unit(int a, int b) {
        int x = a * 0x2545F491 ^ b * 0x6C8E9CF5;
        x ^= x >>> 16;
        x *= 0x7FEB352D;
        x ^= x >>> 15;
        x *= 0x846CA68B;
        x ^= x >>> 16;
        return (x >>> 8 & 0xFFFF) / 65536.0;
    }

    private static int segments(double fraction, int count) {
        return (int) Math.ceil(Math.max(0, Math.min(1, fraction)) * count - 1e-9);
    }

    public static double load(int n, Snapshot s, double elapsed, double time) {
        if (mainframeDown(s, elapsed)) return 0;
        boolean running = s.mode() != Mode.OFFLINE.ordinal();
        double base = (running ? 0.20 : 0.10) + unit(n, 1) * (running ? 0.25 : 0.15);
        double ceiling = 0.93 + unit(n, 2) * 0.07;
        double pace = 0.6 + unit(n, 3) * 0.4;
        double climbed = Math.min(1, Math.pow(Math.min(1, progress(s, elapsed) / P4_STARTS), 1 / pace) + (s.codeYellow() ? 0.03 : 0));
        double wander = 0.05 * Math.sin(time * (0.21 + unit(n, 4) * 0.25) + n * 1.9) + 0.03 * Math.sin(time * (0.9 + unit(n, 5) * 0.7) + n * 3.1);
        return Math.max(0, Math.min(1, base + (ceiling - base) * climbed + wander));
    }

    private static boolean cbl(int i, Matcher m, Snapshot s, double time) {
        if (i < 0 || i >= ReactorConstants.CBLS) return false;
        if (m.group(2).equals("trip")) return s.tripped(i) && blink(time);
        if (m.group(3) != null) return Integer.parseInt(m.group(3)) < segments(s.cbl()[i] / 100, 12);
        return !s.tripped(i) && Integer.parseInt(m.group(4)) < segments(ReactorConstants.laserPercent(s.cblLevel()[i]) / 125, 8);
    }

    private static int activeVents(Snapshot s) {
        int n = 0;
        for (int i = 0; i < ReactorConstants.VENTS; i++) if (s.ventActive(i)) n++;
        return n;
    }

    private static int pumpsRunning(Snapshot s) {
        int n = 0;
        for (int i = 0; i < ReactorConstants.PUMPS; i++) if (s.pumpOn(i) && s.powerOn()) n++;
        return n;
    }

    private static double auxLevel(String link, Snapshot s) {
        if (link.startsWith("mrsa_")) return Math.max(0, Math.min(1, s.integrity() / 100)) * (0.9 + 0.1 * unit(link.charAt(5), 6));
        if (link.equals("vent")) {
            double sum = 0;
            for (int i = 0; i < ReactorConstants.VENTS; i++) sum += s.ventSpeed()[i];
            return sum / ReactorConstants.VENTS;
        }
        double sum = 0;
        for (int i = 0; i < ReactorConstants.PUMPS; i++) if (s.pumpOn(i) && s.powerOn()) sum += s.pumpLevel()[i] / 100;
        return sum / ReactorConstants.PUMPS;
    }

    private static boolean aux(String link, String part, Snapshot s, double elapsed) {
        if (mainframeDown(s, elapsed)) return false;
        if (part.equals("ok")) {
            if (link.startsWith("mrsa_")) return s.integrity() > 0;
            return link.equals("vent") ? activeVents(s) >= 1 : pumpsRunning(s) >= 1;
        }
        return Integer.parseInt(part) < segments(auxLevel(link, s), 10);
    }

    private static boolean net(String link, String part, Snapshot s, double elapsed, double time) {
        double p4 = p4(s, elapsed);
        boolean down = p4 >= MAINFRAME_DOWN_AT;
        boolean p3 = s.meltdown() == Meltdown.P3.ordinal();
        boolean p4Up = s.meltdown() == Meltdown.P4.ordinal();
        int bucket = (int) Math.floor(time * 3);
        int count;
        boolean up;
        boolean warn;
        switch (link) {
            case "datum" -> {
                double q = down ? 0 : p4Up ? 0.6 * (1 - Math.max(0, p4) / MAINFRAME_DOWN_AT) : p3 ? 0.7 : 1;
                count = q <= 0 ? 0 : (int) Math.max(0, Math.min(12, Math.round(q * 12 + (unit(bucket, 11) - 0.5) * 2)));
                up = !down;
                warn = (p3 || p4Up && !down) && blink(time);
            }
            case "aeas" -> {
                count = down ? 5 + (int) (unit(bucket, 13) * 8) : 0;
                up = down;
                warn = !down && (!p4Up || blink(time));
            }
            default -> {
                count = p4Up ? segments(Math.max(0, p4) / MAINFRAME_DOWN_AT, 12) : 1 + (int) (unit((int) Math.floor(time * 2), 7) * 3);
                up = true;
                warn = p4Up && p4 < MAINFRAME_DOWN_AT && blink(time);
            }
        }
        return switch (part) {
            case "up" -> up;
            case "warn" -> warn;
            default -> Integer.parseInt(part) < count;
        };
    }

    public enum Link { UP, DEGRADED, DOWN, STANDBY, BOOTING, UPLOADING, COMPLETE }

    public static Link link(String link, Snapshot s, double elapsed) {
        double p4 = p4(s, elapsed);
        boolean down = p4 >= MAINFRAME_DOWN_AT;
        boolean p3 = s.meltdown() == Meltdown.P3.ordinal();
        boolean p4Up = s.meltdown() == Meltdown.P4.ordinal();
        return switch (link) {
            case "datum" -> down ? Link.DOWN : p3 || p4Up ? Link.DEGRADED : Link.UP;
            case "aeas" -> down ? Link.UP : p4Up ? Link.BOOTING : Link.STANDBY;
            default -> p4Up ? (down ? Link.COMPLETE : Link.UPLOADING) : Link.UP;
        };
    }

    static boolean fault(int n, Snapshot s) {
        boolean running = s.mode() != Mode.OFFLINE.ordinal();
        boolean meltdown = s.meltdown() != Meltdown.NONE.ordinal();
        return switch (n) {
            case 0 -> s.phase() >= Phase.OVERHEAT.ordinal() || meltdown;
            case 1 -> s.pressure() >= INTERLOCK_PRESSURE;
            case 2 -> s.codeYellow() || meltdown;
            case 3 -> anyLaserHigh(s);
            case 4 -> running && pumpsRunning(s) == 0;
            case 5 -> running && activeVents(s) < INTERLOCK_VENTS;
            case 6 -> running && s.fuel() < INTERLOCK_FUEL;
            default -> s.meltdown() == Meltdown.P4.ordinal();
        };
    }

    private static boolean anyLaserHigh(Snapshot s) {
        for (int i = 0; i < ReactorConstants.CBLS; i++) if (s.tripped(i) || s.cbl()[i] >= INTERLOCK_CBL) return true;
        return false;
    }

    public static int healthy(Snapshot s, double elapsed) {
        if (!s.rcmsLinked() || mainframeDown(s, elapsed)) return 0;
        int n = 0;
        for (int i = 0; i < INTERLOCKS; i++) if (!fault(i, s)) n++;
        return n;
    }
}
