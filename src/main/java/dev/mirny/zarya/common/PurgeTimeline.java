package dev.mirny.zarya.common;

import dev.mirny.zarya.common.ReactorConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PurgeTimeline {
    public static final double LENGTH = 130.2;
    public static final double SHUTDOWN_BEFORE_END = 10;
    public static final double SHUTDOWN_AT = LENGTH - SHUTDOWN_BEFORE_END;

    public static final double ANALYSIS_END = 8.4;

    public static final double BREAKERS_FIRST = 10;
    public static final double BREAKER_STEP = 2;

    public static final double MASS_START = 27;
    public static final double MASS_RAMP = 9;
    public static final double MASS_TARGET = 250;
    public static final double MASS_SPREAD = 10;
    public static final double HDEF_START = 38;
    public static final double HDEF_RAMP = 12;
    public static final double HDEF_TARGET = 500;
    public static final double HDEF_SPREAD = 10;

    public static final double CBL_FIRST = 56;
    public static final double CBL_STEP = 2.0;
    public static final double CBLS_RECONNECTED_AT = CBL_FIRST + CBL_STEP * 7 + 2.0;
    public static final double OVERRIDE_AT = CBLS_RECONNECTED_AT + 2;

    public static final double MRSA_RESTART_AT = OVERRIDE_AT + 3;
    public static final double MRSA_ONLINE_AT = MRSA_RESTART_AT + 5;
    public static final double MRSA_START = MRSA_ONLINE_AT + 1;
    public static final double MRSA_RAMP = 14;
    public static final double MRSA_TARGET = 1000;
    public static final double MRSA_SPREAD = 100;

    public static final String DAMAGE = "CATASTROPHIC DAMAGE WILL OCCUR.";

    public static final double MRSA_DONE_AT = MRSA_START + MRSA_RAMP + 0.5;

    public static final double PURGE_COMPLETE_AT = MRSA_DONE_AT + 1.5;
    public static final double ENERGY_LOSS_AT = PURGE_COMPLETE_AT + 2.5;
    public static final double AWAITING_SHUTDOWN_AT = ENERGY_LOSS_AT + 2;
    public static final int COUNTDOWN_FROM = 15;

    private PurgeTimeline() {
    }

    public static double breakerAt(int i) {
        return BREAKERS_FIRST + BREAKER_STEP * i;
    }

    public static double cblAt(int i) {
        return CBL_FIRST + CBL_STEP * i;
    }

    public static double lastCblAt() {
        return cblAt(ReactorConstants.CBLS - 1);
    }

    public static int breakersConfirmed(double age) {
        int n = 0;
        for (int i = 0; i < ReactorConstants.BREAKERS; i++) if (age >= breakerAt(i)) n++;
        return n;
    }

    public static int cblsReconnected(double age) {
        int n = 0;
        for (int i = 0; i < ReactorConstants.CBLS; i++) if (age >= cblAt(i) + RECONNECT_TIME) n++;
        return n;
    }

    public static final double RECONNECT_TIME = 1.2;

    public static int cblsDisengaged(double age) {
        return age >= OVERRIDE_AT ? ReactorConstants.CBLS : 0;
    }

    private static double ramp(double age, double start, double duration) {
        double t = Math.max(0, Math.min(1, (age - start) / duration));
        return t * t * (3 - 2 * t);
    }

    private static double wobble(double age, double phase) {
        return 0.6 * Math.sin(1.9 * age + phase) + 0.4 * Math.sin(3.7 * age + 2.1 * phase);
    }

    public static double massPercent(double age) {
        return ramp(age, MASS_START, MASS_RAMP) * (MASS_TARGET + MASS_SPREAD * wobble(age, 0.3));
    }

    public static double massStress(double age) {
        if (age < MASS_START) return -1;
        double climbed = Math.max(0, Math.min(1, (age - MASS_START) / MASS_RAMP));
        return ReactorConstants.STRESS_FROM * Math.pow(ReactorConstants.STRESS_ERR / ReactorConstants.STRESS_FROM, climbed);
    }

    private static double massStressAt(double percent) {
        return MASS_RAMP * Math.log(percent / ReactorConstants.STRESS_FROM) / Math.log(ReactorConstants.STRESS_ERR / ReactorConstants.STRESS_FROM);
    }

    public static double hdefPercent(double age) {
        return ramp(age, HDEF_START, HDEF_RAMP) * (HDEF_TARGET + HDEF_SPREAD * wobble(age, 1.7));
    }

    public static double mrsaProgress(double age) {
        return ramp(age, MRSA_START, MRSA_RAMP);
    }

    public static double mrsaPercent(double age) {
        return ramp(age, MRSA_START, MRSA_RAMP) * (MRSA_TARGET + MRSA_SPREAD * wobble(age, 2.9));
    }

    public static double untilShutdown(double age) {
        return Math.max(0, SHUTDOWN_AT - age);
    }

    public enum Tone { HEAD, INFO, OK, WARN, BAD }

    public record Line(double at, String text, String status, Tone tone) {
    }

    public static final List<Line> LINES = buildLines();

    public static int linesShown(double age) {
        int n = 0;
        while (n < LINES.size() && age >= LINES.get(n).at()) n++;
        return n;
    }

    private static List<Line> buildLines() {
        List<Line> l = new ArrayList<>();
        add(l, 0.0, "OPERATOR INPUT ON DATUM TERMINAL", "ACCEPTED", Tone.OK);
        add(l, 0.9, "REACTOR PURGE SEQUENCE INITIATED", null, Tone.HEAD);
        add(l, 1.7, "ANALYZING SITUATION", null, Tone.INFO);
        add(l, 2.5, "CORE STATE", "RUNAWAY", Tone.BAD);
        add(l, 3.3, "MRSA STATE", "FAILED", Tone.BAD);
        add(l, 4.1, "AUXILIARY SHIELDING", "FAILING", Tone.BAD);
        add(l, 4.9, "EMERGENCY GENERATORS", "ONLINE", Tone.OK);
        add(l, 5.7, "MAINFRAME - RCMS LINK", "CONNECTED", Tone.OK);
        add(l, 6.5, "PURGE PREREQUISITES", "ALL MET", Tone.OK);
        add(l, 7.0, "BREAKERS, VALVES, MRSA PARTS", "IN PLACE", Tone.OK);
        add(l, 7.5, "SITUATION ANALYZED. PURGE IS VIABLE.", null, Tone.HEAD);

        add(l, 8.9, "VERIFYING BREAKERS", null, Tone.HEAD);
        add(l, 9.5, "READING BREAKER BUS", "OK", Tone.OK);
        for (int i = 0; i < ReactorConstants.BREAKERS; i++) {
            add(l, breakerAt(i), "BREAKER SET " + ReactorConstants.BREAKER_NAMES[i], "ONLINE", Tone.OK);
        }
        add(l, breakerAt(ReactorConstants.BREAKERS - 1) + 1.2, "ALL 8 BREAKER SETS CONFIRMED", "OK", Tone.OK);

        add(l, MASS_START, String.format(Locale.ROOT, "M.A.S.S. RAILS: SETTING %.0f%% CAPACITY. " + DAMAGE, MASS_TARGET), null, Tone.WARN);
        add(l, MASS_START + 2, "M.A.S.S. RAILS CHARGING", null, Tone.INFO);
        add(l, MASS_START + massStressAt(2 * ReactorConstants.STRESS_FROM), "M.A.S.S. RAIL STRESS AT 200%", null, Tone.WARN);
        add(l, MASS_START + 4.5, "M.A.S.S. RAILS AT 100% CAPACITY", null, Tone.INFO);
        add(l, MASS_START + massStressAt(5 * ReactorConstants.STRESS_FROM), "M.A.S.S. RAIL STRESS AT 500%", null, Tone.WARN);
        add(l, MASS_START + 7, "M.A.S.S. RAILS AT 200% CAPACITY", null, Tone.INFO);
        add(l, MASS_START + MASS_RAMP, "M.A.S.S. RAIL STRESS AT 1000%", null, Tone.WARN);
        add(l, MASS_START + MASS_RAMP + 0.5, "M.A.S.S. RAILS", "NOMINAL", Tone.OK);
        add(l, MASS_START + MASS_RAMP + 1.2, "M.A.S.S. RAIL STRESS SENSORS", "ERR", Tone.WARN);
        add(l, HDEF_START, String.format(Locale.ROOT, "HDEF: SETTING %.0f%% CAPACITY", HDEF_TARGET), null, Tone.WARN);
        add(l, HDEF_START + 2, "HDEF CHARGING", null, Tone.INFO);
        add(l, HDEF_START + 5, "HDEF AT 200% CAPACITY", null, Tone.INFO);
        add(l, HDEF_START + 8, "HDEF AT 400% CAPACITY", null, Tone.INFO);
        add(l, HDEF_START + HDEF_RAMP + 0.5, "HDEF", "NOMINAL", Tone.OK);

        add(l, CBL_FIRST - 2.5, "RECONNECTING POWER LASERS", null, Tone.HEAD);
        add(l, CBL_FIRST - 1.2, "RCMS CBL CHANNELS", "OPEN", Tone.OK);
        for (int i = 0; i < ReactorConstants.CBLS; i++) {
            add(l, cblAt(i), "RECONNECTING CBL-" + (i + 1) + " TO REACTOR CORE MANAGEMENT SYSTEM", null, Tone.INFO);
            add(l, cblAt(i) + RECONNECT_TIME, "CBL-" + (i + 1), "RECONNECTED", Tone.OK);
        }
        add(l, CBLS_RECONNECTED_AT, "ALL 8 CBLS RECONNECTED", "OK", Tone.OK);
        add(l, OVERRIDE_AT - 1.2, "RECONNECTIONS COMPLETE. ENGAGING OVERRIDE", null, Tone.HEAD);
        add(l, OVERRIDE_AT, "OVERRIDE: FORCING ALL POWER LASERS OFF", "ENGAGED", Tone.WARN);
        for (int i = 0; i < ReactorConstants.CBLS; i++) {
            add(l, OVERRIDE_AT + 0.4, "CBL-" + (i + 1) + " FORCED DISENGAGE", "DISENGAGED", Tone.WARN);
        }
        add(l, OVERRIDE_AT + 1.6, "ALL 8 POWER LASERS", "DISENGAGED", Tone.OK);
        add(l, OVERRIDE_AT + 2.4, "LASER CONTROL LEVERS LOCKED", null, Tone.INFO);

        add(l, MRSA_RESTART_AT, "MRSA: RESTARTING", null, Tone.HEAD);
        add(l, MRSA_RESTART_AT + 2, "MRSA: REINITIALIZING ARRAYS N, E, S, W", null, Tone.INFO);
        add(l, MRSA_RESTART_AT + 3.6, "MRSA: SELF-TEST", "PASSED", Tone.OK);
        add(l, MRSA_ONLINE_AT, "MRSA", "ONLINE", Tone.OK);
        add(l, MRSA_START, String.format(Locale.ROOT, "MRSA: SETTING %.0f%% CAPACITY. " + DAMAGE, MRSA_TARGET), null, Tone.WARN);
        add(l, MRSA_START + 2, "MRSA CHARGING", null, Tone.INFO);
        add(l, MRSA_START + 5, "MRSA AT 300% CAPACITY", null, Tone.INFO);
        add(l, MRSA_START + 8.5, "MRSA AT 600% CAPACITY", null, Tone.INFO);
        add(l, MRSA_START + 12, "MRSA AT 900% CAPACITY", null, Tone.INFO);
        add(l, MRSA_START + MRSA_RAMP + 0.5, "MRSA", "NOMINAL", Tone.OK);

        add(l, PURGE_COMPLETE_AT, "REACTOR PURGE COMPLETE. AWAITING OUTCOME", null, Tone.HEAD);
        add(l, ENERGY_LOSS_AT, "RAPID ENERGY LOSS DETECTED IN REACTOR CORE", "DETECTED", Tone.WARN);
        add(l, ENERGY_LOSS_AT + 1.2, "REACTOR PURGE", "SUCCESSFUL", Tone.OK);
        add(l, AWAITING_SHUTDOWN_AT, "AWAITING REACTOR SHUTDOWN", null, Tone.WARN);
        for (int n = COUNTDOWN_FROM; n >= 1; n--) {
            add(l, SHUTDOWN_AT - n, "SHUTDOWN IN " + n, null, Tone.WARN);
        }
        add(l, SHUTDOWN_AT, "REACTOR SHUTDOWN", "CONFIRMED", Tone.OK);
        add(l, SHUTDOWN_AT + 2, "REACTOR PURGE COMPLETE", null, Tone.HEAD);
        add(l, SHUTDOWN_AT + 4.5, "PROJECT ZARYA IS SECURED", null, Tone.OK);
        add(l, SHUTDOWN_AT + 7, "THE FACILITY WILL NOW RESET", null, Tone.INFO);
        l.sort((a, b) -> Double.compare(a.at(), b.at()));
        return List.copyOf(l);
    }

    private static void add(List<Line> l, double at, String text, String status, Tone tone) {
        l.add(new Line(at, text, status, tone));
    }
}
