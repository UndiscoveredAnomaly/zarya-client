package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Snapshot;

public final class PanelLive {

    private PanelLive() {
    }

    public static double dial(String id, Snapshot s, double elapsed, double time) {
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

    public static boolean lamp(String id, Snapshot s, double elapsed, double time) {
        if (id.startsWith("fx_")) return background(id, s, time);
        if (id.startsWith("mf_")) return MainframeLive.lamp(id, s, elapsed, time);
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
