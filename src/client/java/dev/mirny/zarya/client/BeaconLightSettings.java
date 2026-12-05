package dev.mirny.zarya.client;

public final class BeaconLightSettings {
    public static final float DEFAULT_GAIN = 6F;
    public static final float DEFAULT_RANGE = BeaconLightMath.RADIUS;
    public static final float DEFAULT_BEAM = 30F;
    public static final float DEFAULT_SPREAD = 38F;
    public static final float DEFAULT_PEAK = 1.7F;
    public static final float DEFAULT_FLOOR = 0.6F;
    public static final float DEFAULT_AMBIENT = 0.08F;
    public static final float DISTANCE = 48F;

    public enum Blend { ADD, SCREEN, MULTIPLY }

    private static volatile boolean enabled = true;
    private static volatile float gain = DEFAULT_GAIN;
    private static volatile float range = DEFAULT_RANGE;
    private static volatile float beam = DEFAULT_BEAM;
    private static volatile float spread = DEFAULT_SPREAD;
    private static volatile float peak = DEFAULT_PEAK;
    private static volatile float floor = DEFAULT_FLOOR;
    private static volatile float ambient = DEFAULT_AMBIENT;
    private static volatile Blend blend = Blend.ADD;
    private static volatile int debug;

    private BeaconLightSettings() {
    }

    public static boolean enabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static float gain() {
        return gain;
    }

    public static void setGain(float value) {
        gain = Math.max(0F, Math.min(40F, value));
    }

    public static float range() {
        return range;
    }

    public static void setRange(float value) {
        range = Math.max(2F, Math.min(BeaconLightMath.RADIUS, value));
    }

    public static float beam() {
        return beam;
    }

    public static void setBeam(float value) {
        beam = Math.max(3F, Math.min(40F, value));
    }

    public static float spread() {
        return spread;
    }

    public static void setSpread(float value) {
        spread = Math.max(10F, Math.min(80F, value));
    }

    public static float peak() {
        return peak;
    }

    public static void setPeak(float value) {
        peak = Math.max(0.5F, Math.min(6F, value));
    }

    public static float floor() {
        return floor;
    }

    public static void setFloor(float value) {
        floor = Math.max(0F, Math.min(1F, value));
    }

    public static float ambient() {
        return ambient;
    }

    public static void setAmbient(float value) {
        ambient = Math.max(0F, Math.min(0.5F, value));
    }

    public static Blend blend() {
        return blend;
    }

    public static void setBlend(Blend value) {
        blend = value;
    }

    public static int debug() {
        return debug;
    }

    public static void setDebug(int value) {
        debug = Math.max(0, Math.min(4, value));
    }

    public static void reset() {
        enabled = true;
        gain = DEFAULT_GAIN;
        range = DEFAULT_RANGE;
        beam = DEFAULT_BEAM;
        spread = DEFAULT_SPREAD;
        peak = DEFAULT_PEAK;
        floor = DEFAULT_FLOOR;
        ambient = DEFAULT_AMBIENT;
        blend = Blend.MULTIPLY;
        debug = 0;
    }
}
