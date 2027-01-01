package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.ShutdownTimeline;
import dev.mirny.zarya.common.Snapshot;

public record CoreLook(boolean lit, float unrest, boolean startup, float bright, float lens, float scale, float ejecta, float infall,
                       float disk, float diskOuter, float horizon, float dim) {
    public static final CoreLook OFF = new CoreLook(false, 0F, false, 1F, 0F);

    public CoreLook(boolean lit, float unrest) {
        this(lit, unrest, false, 1F, 0F);
    }

    public CoreLook(boolean lit, float unrest, boolean startup, float bright, float lens) {
        this(lit, unrest, startup, bright, lens, 1F, 1F, 0F, 0F, 0F, 0F);
    }

    public CoreLook(boolean lit, float unrest, boolean startup, float bright, float lens, float scale, float ejecta, float infall,
                    float disk, float diskOuter, float horizon) {
        this(lit, unrest, startup, bright, lens, scale, ejecta, infall, disk, diskOuter, horizon, 1F);
    }

    public static final double LENS_FADE_IN = 6;
    public static final float[] RIM = {0.475F, 0.685F, 1F};
    public static final double CORE_LIT = 2;
    public static final double CORE_FULL = 3.9;
    public static final double BALL = 5;
    public static final double SPARK = 0.03;
    public static final float MAX_UNREST = 3F;
    public static final int FLARES = 8;

    private static final float[] AMPLITUDE = {0.06F, 0.25F, 0.35F, 0.5F};
    private static final float[] SPEED = {0.25F, 0.8F, 1.2F, 1.8F};

    public static CoreLook of(Snapshot s, double purgeAge) {
        return of(s, purgeAge, s.meltdown() == Meltdown.P4.ordinal() ? ReactorConstants.P4_LENGTH - s.stageTimer() : Double.NEGATIVE_INFINITY);
    }

    public static CoreLook of(Snapshot s, double purgeAge, double p4Clock) {
        return of(s, purgeAge, p4Clock, s.shutdownAge());
    }

    public static CoreLook of(Snapshot s, double purgeAge, double p4Clock, double shutdownAge) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) return OFF;
        if (purgeAge >= PurgeTimeline.SHUTDOWN_AT) return OFF;
        if (s.lasersDisengaged() && shutdownAge >= ShutdownTimeline.CORE_OUT_AT) return OFF;
        int meltdown = s.meltdown();
        boolean melting = meltdown != Meltdown.NONE.ordinal();
        int mode = s.mode();
        boolean lit = !melting && s.coreLit()
                || melting && mode != Mode.OFFLINE.ordinal();
        if (!lit) return OFF;
        if (melting && meltdown == Meltdown.P4.ordinal()) return atP4(p4Clock);
        float dim = (float) ShutdownTimeline.coreDim(shutdownAge, s.shutdownResult());
        return new CoreLook(true, unrest(s) * dim, false, 1F, lens(s), 1F, 1F, 0F, 0F, 0F, 0F, dim);
    }

    public static CoreLook atP4(double t) {
        boolean after = CoreCollapse.collapsed(t);
        return new CoreLook(true, after ? 1F : MAX_UNREST, false, 1F, after ? 0F : 1F, CoreCollapse.radiusScale(t), CoreCollapse.ejecta(t),
                CoreCollapse.infall(t), CoreCollapse.disk(t), CoreCollapse.diskOuter(t), CoreCollapse.horizon(t));
    }

    public static CoreLook now() {
        float test = CoreSettings.test();
        double clock = CoreSettings.clock();
        if (!Double.isNaN(clock)) return atP4(clock);
        if (test >= 0) return new CoreLook(true, test, false, 1F, test >= 2F ? 1F : 0F);
        Snapshot s = ClientState.get();
        CoreLook look = of(s, ClientState.purgeAge(), ClientState.p4Clock(), ClientState.shutdownAge());
        return look.lit && s.meltdown() == Meltdown.NONE.ordinal() ? look.sized(ClientPlant.shown(PlantValue.CORE_SIZE)) : look;
    }

    CoreLook sized(double metres) {
        double ball = metres <= CORE_LIT ? metres : CORE_LIT + (metres - CORE_LIT) * (BALL - CORE_LIT) / (CORE_FULL - CORE_LIT);
        float to = (float) Math.max(SPARK, Math.min(1, ball / BALL));
        return new CoreLook(lit, unrest, startup, bright, lens, to, ejecta, infall, disk, diskOuter, horizon, dim);
    }

    private static float lens(Snapshot s) {
        int meltdown = s.meltdown();
        if (meltdown == Meltdown.P4.ordinal()) return 1F;
        if (meltdown != Meltdown.P3.ordinal()) return 0F;
        return (float) Math.max(0, Math.min(1, (ReactorConstants.P3_LENGTH - s.stageTimer()) / LENS_FADE_IN));
    }

    private static float unrest(Snapshot s) {
        double t = s.stageTimer();
        int meltdown = s.meltdown();
        if (meltdown == Meltdown.P1.ordinal()) return (float) done(t, ReactorConstants.P1_LENGTH);
        if (meltdown == Meltdown.P2.ordinal()) return 1F + (float) done(t, ReactorConstants.P2_LENGTH);
        if (meltdown == Meltdown.P3.ordinal()) return 2F + (float) done(t, ReactorConstants.P3_LENGTH);
        if (meltdown == Meltdown.P4.ordinal()) return MAX_UNREST;
        return 0F;
    }

    private static double done(double timer, double length) {
        return Math.max(0, Math.min(1, 1 - timer / length));
    }

    public float ejectaPerSecond() {
        if (!lit || startup || unrest <= 0F) return 0F;
        return (3F + 9F * Math.min(unrest, MAX_UNREST)) * ejecta;
    }

    public static final double RINGS_FROM = PurgeTimeline.MRSA_START;
    public static final double RINGS_WINDOW = PurgeTimeline.SHUTDOWN_AT - PurgeTimeline.MRSA_START;

    public static double ringIntensity(double purgeAge) {
        return purgeAge < 0 ? 0 : PurgeTimeline.mrsaProgress(purgeAge);
    }

    public static double ringAge(double purgeAge) {
        return purgeAge < 0 ? -1 : purgeAge - RINGS_FROM;
    }

    public float amplitude() {
        return table(AMPLITUDE);
    }

    public float speed() {
        return table(SPEED);
    }

    public float flareLevel() {
        if (unrest <= 1F) return 0F;
        if (unrest <= 2F) return (unrest - 1F) * 3F;
        return 3F + (Math.min(unrest, MAX_UNREST) - 2F) * (FLARES - 3F);
    }

    public float flareReach() {
        return 0.25F + 0.75F * Math.max(0F, Math.min(1F, (unrest - 1F) / 2F));
    }

    private float table(float[] values) {
        float u = Math.max(0F, Math.min(MAX_UNREST, unrest));
        int i = Math.min(2, (int) Math.floor(u));
        return values[i] + (values[i + 1] - values[i]) * (u - i);
    }
}
