package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PanelLive {
    private static final Pattern RESERVOIR_LEVEL = Pattern.compile("reservoir_level_(\\d+)");
    private static final Pattern RESERVOIR_PUMP_LAMP = Pattern.compile("reservoir_pump_(\\d)_(on|off|flow_(\\d+))");

    private PanelLive() {
    }

    public static double dial(String id, Snapshot s, double elapsed, double time) {
        if (id.equals("reservoir_needle")) return Math.max(0, Math.min(1, s.reservoir() / 100));
        return Double.NaN;
    }

    private static final double FLASH_CHANCE = 0.35;

    private static boolean background(String id, Snapshot s, double time) {
        int a = id.indexOf('_'), b = id.lastIndexOf('_');
        String colour = id.substring(a + 1, b);
        boolean meltdown = s.meltdown() != Meltdown.NONE.ordinal();
        boolean active = switch (colour) {
            case "amber" -> s.codeYellow() || meltdown;
            case "red" -> meltdown;
            default -> true;
        };
        if (!active) return false;
        int h = mix(id.hashCode());
        double slot = 0.18 + (h & 7) * 0.05;
        long n = (long) Math.floor(time / slot + ((h >>> 3) & 255) / 16.0);
        int r = mix(h ^ (int) n * 0x27D4EB2F ^ (int) (n >>> 32));
        return (r >>> 8 & 0xFFFF) < FLASH_CHANCE * 0x10000;
    }

    private static int mix(int x) {
        x ^= x >>> 16;
        x *= 0x7FEB352D;
        x ^= x >>> 15;
        x *= 0x846CA68B;
        return x ^ x >>> 16;
    }

    private static final Pattern VENT_LAMP = Pattern.compile("vent_(\\d)_(active|changing|speed_(\\d+))");
    private static final Pattern CBL_LAMP = Pattern.compile("cbl_(\\d)_(high|psi_(\\d+))");
    private static final Pattern COOLANT_LAMP = Pattern.compile("coolant_pump_(\\d)_(on|off|flow_(\\d+))");
    private static final Pattern PURGE_LAMP = Pattern.compile("purge_(?:([ab])_ready|cooldown_(\\d+))");
    private static final int MASS_NOTCHES = 5;
    private static final Pattern RAIL_LAMP = Pattern.compile("mass_rail_(\\d)_(on|off|level_(\\d+))");

    public static double ventSpeed(Snapshot s, int i, double elapsed) {
        double v = s.ventSpeed()[i] + (s.ventTarget(i) ? elapsed / ReactorConstants.VENT_SPOOL_UP : -elapsed / ReactorConstants.VENT_SPOOL_DOWN);
        return Math.max(0, Math.min(1, v));
    }

    private static double reservoirSpeed(Snapshot s, int i, double elapsed) {
        double v = s.reservoirPumpSpeed(i);
        double target = s.reservoirPumpOn(i) ? 1 : 0;
        double step = elapsed / ReactorConstants.RESERVOIR_PUMP_SPOOL;
        return Math.max(0, Math.min(1, v < target ? Math.min(target, v + step) : Math.max(target, v - step)));
    }

    private static int segments(double fraction, int count) {
        return (int) Math.ceil(Math.max(0, Math.min(1, fraction)) * count - 1e-9);
    }

    private static boolean blink(double time) {
        return ((long) (time * 3) & 1) == 0;
    }

    private static int level(double value, int notches) {
        return PanelDefs.level(value, notches);
    }

    private static int index(String digits) {
        return Integer.parseInt(digits) - 1;
    }

    public static boolean lamp(String id, Snapshot s, double elapsed, double time) {
        if (id.startsWith("fx_")) return background(id, s, time);
        if (id.startsWith("mf_")) return MainframeLive.lamp(id, s, elapsed, time);
        if (id.startsWith("oc_")) return OverclockLive.lamp(id, s, time);
        Matcher m;
        if (id.startsWith("vent_") && (m = VENT_LAMP.matcher(id)).matches()) {
            int i = index(m.group(1));
            double v = ventSpeed(s, i, elapsed);
            return switch (m.group(2)) {
                case "active" -> v >= 1;
                case "changing" -> v < 1 && (s.ventTarget(i) || v > 0) && blink(time);
                default -> Integer.parseInt(m.group(3)) < (int) Math.floor(v * 6 + 1e-9);
            };
        }
        if (id.startsWith("cbl_") && (m = CBL_LAMP.matcher(id)).matches()) {
            int i = index(m.group(1));
            double psi = s.cbl()[i] / 100;
            if (m.group(2).equals("high")) return s.tripped(i) || psi > 1 ? blink(time) : psi >= 0.8;
            return Integer.parseInt(m.group(3)) < segments(psi, 8);
        }
        if (id.startsWith("coolant_pump_") && (m = COOLANT_LAMP.matcher(id)).matches()) {
            int i = index(m.group(1));
            boolean running = s.pumpOn(i) && s.powerOn();
            return switch (m.group(2)) {
                case "on" -> running;
                case "off" -> !running;
                default -> running && !s.pumpBroken(i) && Integer.parseInt(m.group(3)) < segments(s.pumpLevel()[i] / 100, 5);
            };
        }
        if (id.startsWith("service_")) {
            return switch (id) {
                case "service_aux_ok", "service_key_ok" -> s.powerOn();
                case "service_aux_fault", "service_key_call" -> !s.powerOn();
                case "service_spare_0" -> s.reservoir() >= ReactorConstants.RESERVOIR_LOW;
                case "service_spare_1" -> s.reservoir() < ReactorConstants.RESERVOIR_LOW;
                default -> false;
            };
        }
        if (id.startsWith("reservoir_")) {
            if ((m = RESERVOIR_LEVEL.matcher(id)).matches()) {
                return Integer.parseInt(m.group(1)) < segments(s.reservoir() / 100, 14);
            }
            if ((m = RESERVOIR_PUMP_LAMP.matcher(id)).matches()) {
                int i = index(m.group(1));
                boolean on = s.reservoirPumpOn(i);
                double speed = reservoirSpeed(s, i, elapsed);
                return switch (m.group(2)) {
                    case "on" -> on && (speed >= 1 || blink(time));
                    case "off" -> !on && (speed <= 0 || blink(time));
                    default -> s.powerOn() && Integer.parseInt(m.group(3)) < segments(speed, 5);
                };
            }
            boolean feeding = false;
            for (int i = 0; i < ReactorConstants.RESERVOIR_PUMPS; i++) {
                feeding |= s.powerOn() && reservoirSpeed(s, i, elapsed) > 0;
            }
            return switch (id) {
                case "reservoir_feed_ok" -> feeding;
                case "reservoir_low" -> s.reservoir() < ReactorConstants.RESERVOIR_LOW && blink(time);
                case "reservoir_empty" -> s.reservoir() <= 0.5;
                case "reservoir_n2_ok" -> s.reservoir() > 10;
                default -> false;
            };
        }
        if (id.startsWith("purge_") && (m = PURGE_LAMP.matcher(id)).matches()) {
            if (m.group(1) != null) return s.atmosphericPurgeReady();
            return Integer.parseInt(m.group(2)) < segments(s.purgeCooldown() / ReactorConstants.PURGE_COOLDOWN, 10);
        }
        if (id.startsWith("mass_rail_") && (m = RAIL_LAMP.matcher(id)).matches()) {
            int i = index(m.group(1));
            if (i < 0 || i >= ReactorConstants.MASS_RAILS) return false;
            boolean on = s.massOn(i);
            return switch (m.group(2)) {
                case "on" -> on;
                case "off" -> !on && (!s.massRebooting(i) || blink(time));
                default -> on && Integer.parseInt(m.group(3)) < level(s.massLevel()[i], MASS_NOTCHES);
            };
        }
        if (id.equals("monitor_power")) return s.monitorState() != Snapshot.MONITORS_OFF;
        if (id.startsWith("rcms_")) {
            return switch (id) {
                case "rcms_link_up", "rcms_safety_on", "rcms_control_on" -> s.rcmsLinked();
                case "rcms_link_down", "rcms_safety_off" -> !s.rcmsLinked();
                default -> false;
            };
        }
        return false;
    }
}
