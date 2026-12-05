package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.StartupTimeline;
import dev.mirny.zarya.common.Snapshot;

public record MrsaLook(boolean lit, float red, float green, float blue, float intensity, float smoke, float fire, float speed,
                       float bloom) {
    public static final float[] BLUE = {0.20F, 0.50F, 1.0F};
    public static final float[] YELLOW = {1.0F, 0.80F, 0.10F};
    public static final float[] WHITE_BLUE = {0.80F, 0.92F, 1.0F};

    private static final MrsaLook DIM = new MrsaLook(false, BLUE[0], BLUE[1], BLUE[2], 0, 0, 0, 1, 0);
    private static final double YELLOW_AT = ReactorConstants.MELTDOWN_INTEGRITY;
    private static final float RUNNING_GLOW = 0.6F;
    private static final float MELTDOWN_GLOW = 0.7F;
    private static final float RUNNING_BLOOM = 0.1F;
    private static final float P1_SMOKE = 1.5F;
    private static final float P2_SMOKE = 5F;
    private static final float P2_FIRE = 1.5F;
    private static final float P4_SMOKE = 18F;
    private static final float P4_FIRE = 5F;
    private static final float P4_SPEED = 2.2F;
    private static final double SMOKE_FADE_START = 10;
    private static final double SMOKE_FADE_END = 125;
    private static final double FIRE_FADE_START = 10;
    private static final double FIRE_FADE_END = 100;
    private static final float PURGE_SMOKE = 90F;
    private static final float PURGE_FIRE = 30F;
    private static final float PURGE_SPEED = 4.4F;
    public static final double SHUTDOWN_FADE = 5;

    public static final double ONLINE_FLASH = 3;

    public static MrsaLook forArray(MrsaLook look, Snapshot s, int array, double startupAge) {
        if (s.mode() != Mode.STARTUP.ordinal() || s.meltdown() != Meltdown.NONE.ordinal() || startupAge < 0) return look;
        double since = startupAge - StartupTimeline.mrsaAt(array);
        if (since < 0) return DIM;
        MrsaLook bright = new MrsaLook(look.lit, look.red, look.green, look.blue, look.intensity, look.smoke, look.fire, look.speed,
                Math.min(1F, look.bloom * (float) StartupTimeline.bloom(startupAge)));
        look = bright;
        if (since >= ONLINE_FLASH || !look.lit) return look;
        float k = (float) (1 - since / ONLINE_FLASH);
        k = k * k;
        return new MrsaLook(true, lerp(look.red, WHITE_BLUE[0], k), lerp(look.green, WHITE_BLUE[1], k), lerp(look.blue, WHITE_BLUE[2], k),
                lerp(look.intensity, 1F, k), look.smoke, look.fire, look.speed, lerp(look.bloom, FLASH_BLOOM, k));
    }

    private static final float FLASH_BLOOM = 0.7F;
    private static final float STARTUP_SMOKE = 1.2F;

    public static MrsaLook of(Snapshot s) {
        return of(s, s.bsodAge(), s.purgeAge());
    }

    public static MrsaLook of(Snapshot s, double p4Age) {
        return of(s, p4Age, s.purgeAge());
    }

    public static MrsaLook now() {
        float test = GlowSettings.test();
        if (test > 0) return new MrsaLook(true, WHITE_BLUE[0], WHITE_BLUE[1], WHITE_BLUE[2], 1F, 0, 0, 1, test);
        return of(ClientState.get(), ClientState.bsodAge(), ClientState.purgeAge());
    }

    public static MrsaLook of(Snapshot s, double p4Age, double purgeAge) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) return DIM;
        MrsaLook base = base(s, p4Age);
        return purgeAge >= 0 && base.lit() ? purged(base, purgeAge) : base;
    }

    private static float startupSmoke(Snapshot s) {
        if (s.mode() != Mode.STARTUP.ordinal() || s.startupAge() < StartupTimeline.MRSA_AT) return 0F;
        double rise = Math.min(1, (s.startupAge() - StartupTimeline.MRSA_AT) / 4);
        double fall = 1 - Math.max(0, Math.min(1, (s.startupAge() - StartupTimeline.PEAK_AT) / (StartupTimeline.LENGTH - StartupTimeline.PEAK_AT)));
        return (float) (STARTUP_SMOKE * rise * fall);
    }

    private static MrsaLook base(Snapshot s, double p4Age) {
        int meltdown = s.meltdown();
        if (meltdown == Meltdown.NONE.ordinal() && s.mode() == Mode.OFFLINE.ordinal()) return DIM;

        double yellow = Math.max(0, Math.min(1, (100 - s.integrity()) / (100 - YELLOW_AT)));
        float r = (float) (BLUE[0] + (YELLOW[0] - BLUE[0]) * yellow);
        float g = (float) (BLUE[1] + (YELLOW[1] - BLUE[1]) * yellow);
        float b = (float) (BLUE[2] + (YELLOW[2] - BLUE[2]) * yellow);

        if (meltdown == Meltdown.NONE.ordinal()) {
            return new MrsaLook(true, r, g, b, RUNNING_GLOW, startupSmoke(s), 0, 1, RUNNING_BLOOM);
        }

        float p3 = (float) Math.max(0, Math.min(1, 1 - s.stageTimer() / ReactorConstants.P3_LENGTH));
        if (meltdown == Meltdown.P1.ordinal()) return new MrsaLook(true, r, g, b, MELTDOWN_GLOW, P1_SMOKE, 0, 1, RUNNING_BLOOM);
        if (meltdown == Meltdown.P2.ordinal()) return new MrsaLook(true, r, g, b, MELTDOWN_GLOW, P2_SMOKE, P2_FIRE, 1, RUNNING_BLOOM);
        if (meltdown == Meltdown.P3.ordinal()) {
            return new MrsaLook(true, r, g, b, MELTDOWN_GLOW + (1 - MELTDOWN_GLOW) * p3, lerp(P2_SMOKE, P4_SMOKE, p3),
                    lerp(P2_FIRE, P4_FIRE, p3), lerp(1, P4_SPEED, p3), RUNNING_BLOOM);
        }
        float smoke = fade(p4Age, SMOKE_FADE_START, SMOKE_FADE_END);
        float fire = fade(p4Age, FIRE_FADE_START, FIRE_FADE_END);
        return new MrsaLook(true, r, g, b, 1.0F, P4_SMOKE * smoke, P4_FIRE * fire, 1 + (P4_SPEED - 1) * smoke, RUNNING_BLOOM);
    }

    private static MrsaLook purged(MrsaLook base, double age) {
        float climb = (float) PurgeTimeline.mrsaProgress(age);
        float hold = (float) (1 - Math.max(0, Math.min(1, (age - PurgeTimeline.SHUTDOWN_AT) / SHUTDOWN_FADE)));
        return new MrsaLook(hold > 0,
                lerp(base.red, WHITE_BLUE[0], climb), lerp(base.green, WHITE_BLUE[1], climb), lerp(base.blue, WHITE_BLUE[2], climb),
                lerp(base.intensity, 1F, climb) * hold,
                lerp(base.smoke, PURGE_SMOKE, climb) * hold, lerp(base.fire, PURGE_FIRE, climb) * hold,
                lerp(base.speed, PURGE_SPEED, climb), lerp(base.bloom, 1F, climb) * hold);
    }

    private static float fade(double age, double from, double to) {
        return (float) Math.max(0, Math.min(1, 1 - (age - from) / (to - from)));
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    public int argb() {
        return 0xFF000000 | channel(red, intensity) << 16 | channel(green, intensity) << 8 | channel(blue, intensity);
    }

    public int bloomArgb() {
        return 0xFF000000 | channel(red, bloom) << 16 | channel(green, bloom) << 8 | channel(blue, bloom);
    }

    private static int channel(float c, float strength) {
        return Math.max(0, Math.min(255, Math.round(c * strength * 255)));
    }
}
