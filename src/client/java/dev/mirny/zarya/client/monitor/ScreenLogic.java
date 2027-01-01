package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.EvacScript;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class ScreenLogic {
    public enum ChamberState {
        SAFE_TO_ENTER, SUIT_REQUIRED, DO_NOT_ENTER
    }

    public enum EvacStage {
        CLOSED, INBOUND, BOARDING, DOORS_CLOSING, DEPARTED, ARRIVED
    }

    public record Weather(double tempC, double windMs, int windDir, double visibilityKm, double pressureKpa) {
        private static final String[] COMPASS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

        public String windDirName() {
            return COMPASS[Math.floorMod(windDir, COMPASS.length)];
        }
    }

    private ScreenLogic() {
    }

    public static boolean lockdown(Snapshot s, double p4Age) {
        return s.meltdown() == Meltdown.P4.ordinal() && p4Age >= ReactorConstants.P4_LOCKDOWN_AT;
    }

    public static ChamberState chamberState(Snapshot s) {
        if (s.meltdown() >= Meltdown.P2.ordinal()) return ChamberState.DO_NOT_ENTER;
        if (s.mode() == Mode.OFFLINE.ordinal()) return ChamberState.SAFE_TO_ENTER;
        return ChamberState.SUIT_REQUIRED;
    }

    public static EvacStage evacStage(double evacAge, double departAt) {
        if (evacAge < 0) return EvacStage.CLOSED;
        if (evacAge < EvacScript.arriveAt(departAt)) return EvacStage.INBOUND;
        if (evacAge < EvacScript.doorsClose(departAt)) return EvacStage.BOARDING;
        if (evacAge < departAt) return EvacStage.DOORS_CLOSING;
        if (evacAge < EvacScript.stationAt(departAt)) return EvacStage.DEPARTED;
        return EvacStage.ARRIVED;
    }

    public static double evacSecondsToNext(double evacAge, double departAt) {
        return switch (evacStage(evacAge, departAt)) {
            case INBOUND -> EvacScript.arriveAt(departAt) - evacAge;
            case BOARDING -> EvacScript.doorsClose(departAt) - evacAge;
            case DOORS_CLOSING -> departAt - evacAge;
            case CLOSED, DEPARTED, ARRIVED -> 0;
        };
    }

    public static String evacName(boolean transfer) {
        return transfer ? "CREW TRANSFER" : "EVACUATION";
    }

    public static String evacHeadline(EvacStage stage, boolean transfer) {
        return switch (stage) {
            case CLOSED -> evacName(transfer) + " CLOSED";
            case INBOUND -> transfer ? "CREW TRANSFER CALLED" : "EVACUATION AUTHORIZED";
            case BOARDING -> "BOARD THE TRAIN NOW";
            case DOORS_CLOSING -> "DOORS CLOSING";
            case DEPARTED -> "TRAIN DEPARTED";
            case ARRIVED -> "TRAIN AT DESTINATION";
        };
    }

    public static String evacDetail(EvacStage stage, boolean transfer) {
        return switch (stage) {
            case CLOSED -> "NO TRAIN CALLED";
            case INBOUND -> "PROCEED TO THE PLATFORM";
            case BOARDING -> "ALL PERSONNEL";
            case DOORS_CLOSING -> "STAND BACK FROM THE DOORS";
            case DEPARTED -> transfer ? "EN ROUTE" : "REMAINING PERSONNEL REPORT TO SHELTER";
            case ARRIVED -> "SHIFT COMPLETE";
        };
    }

    public static Weather weather(float time) {
        double temp = 487 + 2.5 * Math.sin(time / 900.0) + 0.6 * Math.sin(time / 137.0 + 0.7);
        double wind = clamp(1.6 + 0.9 * Math.sin(time / 420.0 + 1.3) + 0.3 * Math.sin(time / 97.0), 0.2, 3);
        double bearing = 0.5 + 0.5 * Math.sin(time / 730.0 + 0.4);
        int dir = (int) Math.floor(bearing * 8) % 8;
        double visibility = 2.4 + 0.8 * Math.sin(time / 600.0 + 2);
        double pressure = 12_000 + 35 * Math.sin(time / 1100.0) + 8 * Math.sin(time / 160.0);
        return new Weather(temp, wind, dir, visibility, pressure);
    }

    public static int noticeIndex(float time, int count) {
        if (count <= 0) return 0;
        return (int) Math.floor(Math.max(0, time) / 13) % count;
    }

    public static String clock(float time) {
        long seconds = (long) Math.max(0, time);
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600 % 24, seconds / 60 % 60, seconds % 60);
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
