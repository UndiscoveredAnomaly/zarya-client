package dev.mirny.zarya.client;

public final class ShockwaveSettings {
    public enum Param {
        RADIUS("radius", 64F, 8F, 400F, "how far (blocks) the sphere swells to"),
        DURATION("duration", 3F, 0.2F, 30F, "seconds from the ball to that radius"),
        EASE("ease", 2F, 0.3F, 6F, "swell curve: 1 steady, more is a fast burst that slows"),
        OPACITY("opacity", 0.6F, 0.05F, 1F, "brightness of the sphere as it starts (1 is full blue-white)"),
        FADE("fade", 1F, 0.2F, 4F, "fade curve: 1 steady, more is a quick fade"),
        RANGE("range", 150F, 10F, 1000F, "blocks from the core within which the shake and sound are felt"),
        VOLUME("volume", 1F, 0F, 2F, "volume of core_shockwave (0 is silent)"),
        PITCH("pitch", 1F, 0.5F, 2F, "pitch of core_shockwave"),
        SHAKE("shake", 3F, 0F, 12F, "screen shake: degrees at the core (0 is none)"),
        SHAKE_TIME("shakeTime", 3.5F, 0.1F, 30F, "screen shake: seconds"),
        SHAKE_HZ("shakeHz", 10F, 0.5F, 60F, "screen shake: how fast it moves"),
        SHAKE_DECAY("shakeDecay", 1.5F, 0.1F, 8F, "screen shake: 1 dies steadily, more is a hard hit that settles");

        public final String key;
        public final float standard;
        public final float min;
        public final float max;
        public final String about;

        Param(String key, float standard, float min, float max, String about) {
            this.key = key;
            this.standard = standard;
            this.min = min;
            this.max = max;
            this.about = about;
        }
    }

    public enum Trigger {
        P1("p1", "meltdown phase 1 starts"),
        PURGE("purge", "the reactor shuts down during the Reactor Purge"),
        STARTUP("startup", "the startup's ignition and the MRSA coming online"),
        COLLAPSE("collapse", "the core collapsing into a singularity in P4");

        public final String key;
        public final String about;

        Trigger(String key, String about) {
            this.key = key;
            this.about = about;
        }
    }

    private static final float[] VALUES = new float[Param.values().length];
    private static final boolean[] ON = new boolean[Trigger.values().length];

    static {
        reset();
    }

    private ShockwaveSettings() {
    }

    public static float get(Param param) {
        return VALUES[param.ordinal()];
    }

    public static void set(Param param, float value) {
        VALUES[param.ordinal()] = Math.max(param.min, Math.min(param.max, value));
    }

    public static boolean on(Trigger trigger) {
        return ON[trigger.ordinal()];
    }

    public static void setOn(Trigger trigger, boolean value) {
        ON[trigger.ordinal()] = value;
    }

    public static void reset() {
        for (Param p : Param.values()) VALUES[p.ordinal()] = p.standard;
        java.util.Arrays.fill(ON, true);
    }

    static Shockwave.Spec spec() {
        return new Shockwave.Spec(get(Param.RADIUS), get(Param.DURATION), get(Param.EASE), get(Param.OPACITY), get(Param.FADE),
                get(Param.RANGE), get(Param.VOLUME), get(Param.PITCH),
                new ScreenShake.Spec(get(Param.SHAKE), get(Param.SHAKE_TIME), get(Param.SHAKE_HZ), get(Param.SHAKE_DECAY)));
    }
}
