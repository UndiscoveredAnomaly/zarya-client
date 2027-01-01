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
        double coolant, double reservoir, double cblPower, double powerMw,
        double purgeCooldown, double stageTimer,
        boolean gensOn, boolean powerOn, boolean evacOpen, boolean codeYellow,
        int ventBits, int trippedBits, double[] cbl, double[] cblLevel, double[] pumpLevel, int pumpBits,
        int reservoirBits,
        double[] reservoirSpeed,
        int monitorState, double bootAge, int monitorError, double failAge, double bsodAge,
        boolean rcmsLinked, double purgeAge, int genBits, double[] genSpeed, double[] ventSpeed,
        boolean massOn, double massLevel, double massStress,
        int cblPurgeBits, double[] cblCooldown,
        int[] ports, double evacAge, double shutdownAge, int shutdownResult,
        int alert, double standDown, double endAge,
        int grid, int gridBits, double demandMw, boolean meetingDemand, double[] genFuel,
        int qpuBits, int qpuSeed, double qpuGlitchAge, double evacDepartAt, boolean evacTransfer,
        boolean mrsaMusic) {

    public static final double LASERS_OFF = -25;

    public static final int MONITORS_OFF = 0;
    public static final int MONITORS_BLANK = 1;
    public static final int MONITORS_ON = 2;
    public static final int MONITORS_EMERGENCY = 3;
    public static final int MONITORS_BSOD = 4;
    public static final int MONITORS_PURGE = 5;

    public Snapshot withReadouts(double temp, double pressure, double stress, double integrity, double fuel, double powerMw,
                                 double reservoir, double demandMw, double massStress, double[] genFuel) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massOn, massLevel,
                massStress, cblPurgeBits, cblCooldown, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt, evacTransfer, mrsaMusic);
    }

    public Snapshot withMonitorError(int code) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                code, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massOn, massLevel,
                massStress, cblPurgeBits, cblCooldown, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt, evacTransfer, mrsaMusic);
    }

    public Snapshot withQpu(int bits, int seed, double glitch) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massOn, massLevel,
                massStress, cblPurgeBits, cblCooldown, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, bits, seed,
                glitch, evacDepartAt, evacTransfer, mrsaMusic);
    }

    public Snapshot withMonitorState(int state) {
        return new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity, fuel, coolant, reservoir,
                cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen, codeYellow,
                ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, state, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed, massOn, massLevel,
                massStress, cblPurgeBits, cblCooldown, ports, evacAge, shutdownAge,
                shutdownResult, alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed,
                qpuGlitchAge, evacDepartAt, evacTransfer, mrsaMusic);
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
        return reservoirPumpOn(i) && reservoirPumpSpeed(i) > 0.02;
    }

    public double reservoirPumpSpeed(int i) {
        return i >= 0 && i < reservoirSpeed.length ? reservoirSpeed[i] : 0;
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

    public boolean genRunning(int i) {
        return (genBits & (1 << i)) != 0;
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

    public boolean lasersFiring() {
        return cblPower > LASERS_OFF;
    }

    public double laserPercent() {
        return Math.max(0, cblPower - LASERS_OFF);
    }

    public boolean coreLit() {
        return mode == Mode.RUNNING.ordinal() || mode == Mode.STARTUP.ordinal() && temp > ReactorHazards.STARTED_K;
    }

    public boolean criticalAlarm() {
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
        return new Snapshot(0, 0, 0, 0, ReactorTemps.AMBIENT_K, ReactorConstants.SEALED_PRESSURE, 0, 100, 100,
                0, 50, 0, 0, 0, 0, false, true, false, false, 0b111111, 0, new double[ReactorConstants.CBLS],
                new double[ReactorConstants.CBLS], new double[ReactorConstants.PUMPS], 0b111, 0b111, new double[ReactorConstants.RESERVOIR_PUMPS], MONITORS_OFF, -1, -1, -1, -1, true, -1, 0, new double[ReactorConstants.GENERATORS],
                new double[ReactorConstants.VENTS], true, 0,
                0, 0, new double[ReactorConstants.CBLS],
                idlePorts(), -1, -1, 0, AlertCode.GREEN.ordinal(), -1, -1,
                Grid.EXTERNAL.ordinal(), 1 << Grid.EXTERNAL.ordinal(), 0, false, filled(ReactorConstants.GENERATORS, 1), 0, 0, -1, EvacScript.IDLE_DEPART_AT, false, false);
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
