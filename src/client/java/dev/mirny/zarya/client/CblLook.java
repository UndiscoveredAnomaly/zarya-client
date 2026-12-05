package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.StartupTimeline;
import dev.mirny.zarya.common.Snapshot;

public record CblLook(boolean live, float beam, float heat, boolean tripped, Lamps lamps, float charge, float power) {
    public enum Lamps { OFF, GREEN, YELLOW_FLASH, RED, RED_BLINK, CHARGING }

    public CblLook(boolean live, float beam, float heat, boolean tripped, Lamps lamps, float charge) {
        this(live, beam, heat, tripped, lamps, charge, 1F);
    }

    public CblLook(boolean live, float beam, float heat, boolean tripped, Lamps lamps) {
        this(live, beam, heat, tripped, lamps, 0F, 1F);
    }

    public static final CblLook OFF = new CblLook(false, 0F, 0F, false, Lamps.OFF);
    public static final float[] BLUE = {0.25F, 0.55F, 1.0F};
    public static final float[] GREEN = {0.2F, 1.0F, 0.35F};
    public static final float[] YELLOW = {1.0F, 0.85F, 0.08F};
    public static final float[] RED = {1.0F, 0.12F, 0.08F};
    public static final int COLLARS = 4;
    public static final double BLINK = 2.0;
    public static final double HEAT_FROM = 80;
    public static final float BEAM = 1F;

    public CblLook(boolean live, float beam, float heat, boolean tripped) {
        this(live, beam, heat, tripped, tripped ? Lamps.RED_BLINK : live ? Lamps.GREEN : Lamps.OFF);
    }

    public static CblLook of(Snapshot s, int laser) {
        return of(s, laser, s.startupAge());
    }

    public static CblLook of(Snapshot s, int laser, double startupAge) {
        return of(s, laser, startupAge, Double.NEGATIVE_INFINITY);
    }

    public static CblLook of(Snapshot s, int laser, double startupAge, double p4Clock) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) return OFF;
        boolean p4 = s.meltdown() == Meltdown.P4.ordinal();
        if (p4 && CblDeaths.dead(laser, p4Clock)) return OFF;
        CblLook look = ofRunning(s, laser, startupAge);
        return p4 && !CblDeaths.on(laser, p4Clock) ? look.withPower(0F) : look;
    }

    private CblLook withPower(float power) {
        return new CblLook(live, beam, heat, tripped, lamps, charge, power);
    }

    private static CblLook ofRunning(Snapshot s, int laser, double startupAge) {
        Mode mode = Mode.values()[s.mode()];
        if (mode == Mode.STARTUP && s.meltdown() == Meltdown.NONE.ordinal() && startupAge >= 0
                && startupAge < StartupTimeline.fireAt(laser)) {
            return startupAge < StartupTimeline.CHARGE_AT ? OFF
                    : new CblLook(false, 0F, 0F, false, Lamps.CHARGING, (float) StartupTimeline.charge(laser, startupAge));
        }
        boolean melting = s.meltdown() != Meltdown.NONE.ordinal();
        if (mode == Mode.OFFLINE) return OFF;
        if (mode == Mode.STALLING && !melting) return OFF;
        if (s.purgeAge() >= PurgeTimeline.OVERRIDE_AT || s.lasersDisengaged()) return OFF;
        float heat = (float) Math.max(0, Math.min(1, (s.cbl()[laser] - HEAT_FROM) / (100 - HEAT_FROM)));
        if (s.tripped(laser)) return new CblLook(false, 0F, heat, true, Lamps.RED_BLINK);
        Lamps lamps = melting ? Lamps.RED : s.codeYellow() || s.cbl()[laser] >= HEAT_FROM ? Lamps.YELLOW_FLASH : Lamps.GREEN;
        return new CblLook(true, BEAM, heat, false, lamps);
    }

    public static CblLook now(int laser) {
        float test = CblSettings.testPower();
        if (test >= 0) {
            float heat = CblSettings.testHeat();
            return new CblLook(true, BEAM, heat / 100F, false, heat >= HEAT_FROM ? Lamps.YELLOW_FLASH : Lamps.GREEN);
        }
        return of(ClientState.get(), laser, ClientState.startupAge(), ClientState.p4Clock());
    }

    public float[] halo() {
        return BLUE;
    }

    public int collarsLit() {
        return lamps == Lamps.OFF ? 0 : lamps == Lamps.CHARGING ? (int) Math.ceil(charge * COLLARS - 1e-6) : COLLARS;
    }

    public boolean lampsLit(int k, double time) {
        if (power <= 0.5F) return false;
        return switch (lamps) {
            case OFF -> false;
            case GREEN, RED -> k < COLLARS;
            case CHARGING -> k < (int) Math.floor(charge * COLLARS) || k == (int) Math.floor(charge * COLLARS) && ((long) Math.floor(time * 6)) % 2 == 0;
            case YELLOW_FLASH -> ((long) Math.floor(time * BLINK)) % 2 == 0;
            case RED_BLINK -> ((long) Math.floor(time * BLINK * 2)) % 2 == 0;
        };
    }

    public float[] lampColour() {
        return switch (lamps) {
            case YELLOW_FLASH, CHARGING -> YELLOW;
            case RED, RED_BLINK -> RED;
            default -> GREEN;
        };
    }

    public float flicker(double time) {
        double noise = 0.5 + 0.5 * Math.sin(time * 37.0 + 3.0 * Math.sin(time * 11.0));
        return power * (float) (1 - (0.05 + 0.25 * heat) * noise);
    }

    public static int argb(float[] rgb, float strength) {
        return 0xFF000000 | channel(rgb[0], strength) << 16 | channel(rgb[1], strength) << 8 | channel(rgb[2], strength);
    }

    public static int argb(float[] rgb, float strength, float alpha) {
        return Math.max(0, Math.min(255, Math.round(alpha * 255))) << 24 | channel(rgb[0], strength) << 16 | channel(rgb[1], strength) << 8
                | channel(rgb[2], strength);
    }

    private static int channel(float c, float strength) {
        return Math.max(0, Math.min(255, Math.round(c * strength * 255)));
    }
}
