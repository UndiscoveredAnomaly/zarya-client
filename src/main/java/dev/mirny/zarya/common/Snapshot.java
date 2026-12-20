package dev.mirny.zarya.common;

import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.FanState;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ShutdownTimeline;

public record Snapshot(
        int mode, int phase, int meltdown, int outcome,
        double temp, double pressure, double stress, double integrity, double fuel,
        double coolant, double reservoir, double overclock, double overclockRamp, double cblPower, double powerMw,
        double purgeCooldown, double stageTimer,
        boolean gensOn, boolean powerOn, boolean evacOpen, boolean codeYellow,
        int ventBits, int trippedBits, double[] cbl, double[] cblLevel, double[] pumpLevel, int pumpBits,
        int reservoirBits,
        double[] reservoirSpeed,
        int monitorState, double bootAge, int monitorError, double failAge, double bsodAge,
        boolean rcmsLinked, double purgeAge, int genBits, double[] genSpeed, double[] ventSpeed,
        int massBits, double[] massLevel, double[] massStress, double[] massReboot,
        int cblPurgeBits, double[] cblCooldown,
        boolean prep, double startupAge, int[] ports, double evacAge, double shutdownAge, int shutdownResult,
        int alert, double standDown, double endAge,
        int grid, int gridBits, double demandMw, boolean meetingDemand, double[] genFuel,
        int qpuBits, int qpuSeed, double qpuGlitchAge, double evacDepartAt) {

    public static final int MONITORS_OFF = 0;
    public static final int MONITORS_BLANK = 1;
    public static final int MONITORS_ON = 2;
    public static final int MONITORS_EMERGENCY = 3;
    public static final int MONITORS_BSOD = 4;
    public static final int MONITORS_PURGE = 5;

    public static String kelvin(double k) {
        return k >= 1e7 ? String.format(java.util.Locale.ROOT, "%.1f MK", k / 1e6) : String.format(java.util.Locale.ROOT, "%,.0f K", k);
    }

    public Snapshot withReadouts(double temp, double pressure, double stress, double integrity, double fuel, double powerMw,
                                 double reservoir, double demandMw, double[] massStress, double[] genFuel) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                overclock, overclockRamp, cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massBits, massLevel,
                massStress, massReboot, cblPurgeBits, cblCooldown, prep, startupAge, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt);
    }

    public Snapshot withMonitorError(int code) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                overclock, overclockRamp, cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                code, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massBits, massLevel,
                massStress, massReboot, cblPurgeBits, cblCooldown, prep, startupAge, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt);
    }

    public Snapshot withQpu(int bits, int seed, double glitch) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                overclock, overclockRamp, cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massBits, massLevel,
                massStress, massReboot, cblPurgeBits, cblCooldown, prep, startupAge, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, bits, seed,
                glitch, evacDepartAt);
    }

    public Snapshot withMonitorState(int state) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                overclock, overclockRamp, cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, state, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massBits, massLevel,
                massStress, massReboot, cblPurgeBits, cblCooldown, prep, startupAge, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt);
    }

    public QpuHealth qpuHealth(int unit) {
        return QpuHealth.unpack(qpuBits, unit);
    }

    public boolean qpuPulled(int unit) {
        return QpuHealth.unpackPulled(qpuBits, unit);
    }

    public boolean vent(int i) {
        return (ventBits & (1 << i)) != 0;
    }

    public boolean cblPurging(int i) {
        return (cblPurgeBits & (1 << i)) != 0;
    }

    public int portCell(int p) {
        return (ports[p] & 15) - 1;
    }

    public boolean portOpen(int p) {
        return (ports[p] & 16) != 0;
    }

    public int portFuel(int p) {
        return (ports[p] >> 5) & 127;
    }

    public static int packPort(int cell, boolean open, double fuel) {
        int pct = (int) Math.max(0, Math.min(100, Math.round(fuel)));
        return (cell + 1) | (open ? 16 : 0) | (pct << 5);
    }

    public AlertCode alertCode() {
        return AlertCode.values()[alert];
    }

    public boolean startingUp() {
        return startupAge >= 0;
    }

    public boolean tripped(int i) {
        return (trippedBits & (1 << i)) != 0;
    }

    public boolean pumpOn(int i) {
        return (pumpBits & (1 << i)) != 0;
    }

    public boolean pumpBroken(int i) {
        return (pumpBits & (1 << (ReactorConstants.PUMPS + i))) != 0;
    }

    public boolean reservoirPumpOn(int i) {
        return (reservoirBits & (1 << i)) != 0;
    }

    public boolean reservoirPumpRunning(int i) {
        return reservoirPumpOn(i) && reservoirPumpSpeed(i) >= 1 && powerOn;
    }

    public double reservoirPumpSpeed(int i) {
        return i >= 0 && i < reservoirSpeed.length ? reservoirSpeed[i] : 0;
    }

    public boolean massOn(int i) {
        return (massBits & (1 << i)) != 0;
    }

    public boolean massRebooting(int i) {
        return massReboot[i] > 0;
    }

    public boolean massErr(int i) {
        return massStress[i] >= ReactorConstants.STRESS_ERR;
    }

    public boolean massCarrying(int i) {
        return massOn(i) && !massRebooting(i);
    }

    public boolean auxiliaryShielding() {
        return meltdown >= Meltdown.P2.ordinal();
    }

    public boolean stressErr() {
        return stress >= ReactorConstants.STRESS_ERR;
    }

    public boolean ventActive(int i) {
        return ventSpeed[i] >= 1;
    }

    public boolean ventTarget(int i) {
        return vent(i) && powerOn;
    }

    public FanState fan(int i) {
        if (ventActive(i)) return FanState.ON;
        if (ventTarget(i)) return FanState.STARTING;
        return ventSpeed[i] > 0 ? FanState.SLOWING : FanState.OFF;
    }

    public boolean atmosphericPurgeReady() {
        return powerOn && mode != Mode.OFFLINE.ordinal() && meltdown == Meltdown.NONE.ordinal()
                && failAge < 0 && purgeCooldown <= 0;
    }

    public boolean fuelPump(int i) {
        return (genBits & (1 << i)) != 0;
    }

    public boolean genRunning(int i) {
        return (genBits & (1 << (ReactorConstants.GENERATORS + i))) != 0;
    }

    public Grid gridSelected() {
        return Grid.byOrdinal(grid);
    }

    public String powerSource() {
        Grid g = gridSelected();
        return powerOn && g != Grid.NONE ? g.display : "OFFLINE";
    }

    public boolean gridUp(Grid g) {
        return (gridBits & (1 << g.ordinal())) != 0;
    }

    public double genFuelLevel(int i) {
        return i >= 0 && i < genFuel.length ? genFuel[i] : 0;
    }

    public boolean genReady(int i) {
        return genSpeed[i] >= ReactorConstants.GEN_READY;
    }

    private boolean unresolved() {
        return outcome == Outcome.NONE.ordinal();
    }

    public boolean ambienceOn() {
        return mode != Mode.OFFLINE.ordinal() && outcome != Outcome.KABOOM.ordinal();
    }

    public boolean startupAlarm() {
        return prep || startingUp();
    }

    public boolean powersurgeAlarm() {
        return unresolved() && phase == Phase.CRITICAL.ordinal() && !mrsaAlarm();
    }

    public boolean mrsaAlarm() {
        return unresolved() && !reactorSilenced() && (codeYellow || meltdown != Meltdown.NONE.ordinal());
    }

    public boolean meltdownAlarm() {
        return unresolved() && !reactorSilenced() && meltdown != Meltdown.NONE.ordinal()
                && (failAge < 0 || failAge >= ReactorConstants.FAIL_CODE_RED_AT);
    }

    public boolean shuttingDown() {
        return shutdownAge >= 0;
    }

    public boolean cblStuck() {
        return shutdownResult == ShutdownTimeline.FAILED;
    }

    public boolean lasersDisengaged() {
        return shutdownResult == ShutdownTimeline.DISENGAGED;
    }

    public boolean reactorSilenced() {
        return lasersDisengaged() && shutdownAge >= ShutdownTimeline.CORE_OUT_AT;
    }

    public static Snapshot idle() {
        return new Snapshot(0, 0, 0, 0, ReactorConstants.AMBIENT, ReactorConstants.SEALED_PRESSURE, 0, 100, 100,
                50, 100, 0, 0, 50, 0, 0, 0, false, true, false, false, 0b111111, 0, new double[ReactorConstants.CBLS],
                filled(ReactorConstants.CBLS, 50), filled(ReactorConstants.PUMPS, 50), 0b111, 0b111, filled(ReactorConstants.RESERVOIR_PUMPS, 1), MONITORS_OFF, -1, -1, -1, -1, true, -1, 0, new double[ReactorConstants.GENERATORS],
                filled(ReactorConstants.VENTS, 1), 0b11, filled(ReactorConstants.MASS_RAILS, ReactorConstants.MASS_START_LEVEL),
                new double[ReactorConstants.MASS_RAILS], new double[ReactorConstants.MASS_RAILS], 0, new double[ReactorConstants.CBLS],
                false, -1, idlePorts(), -1, -1, 0, AlertCode.GREEN.ordinal(), -1, -1,
                Grid.EXTERNAL.ordinal(), 1 << Grid.EXTERNAL.ordinal(), 0, false, filled(ReactorConstants.GENERATORS, 1), 0, 0, -1, EvacScript.DEPART_AT);
    }

    private static int[] idlePorts() {
        int[] ports = new int[ReactorConstants.FUEL_PORTS];
        java.util.Arrays.fill(ports, packPort(CellType.STABLE.ordinal(), false, 100));
        return ports;
    }

    private static double[] filled(int n, double v) {
        double[] a = new double[n];
        java.util.Arrays.fill(a, v);
        return a;
    }
}
