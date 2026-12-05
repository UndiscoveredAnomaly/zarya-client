package dev.mirny.zarya.client;

public final class GlowSettings {
    public static final float DEFAULT_GAIN = 3F;
    public static final float DEFAULT_RADIUS = 1F;

    private static volatile float gain = DEFAULT_GAIN;
    private static volatile float radius = DEFAULT_RADIUS;
    private static volatile float test;
    private static volatile boolean depthTest = true;
    private static volatile float margin = 1F;

    private GlowSettings() {
    }

    public static float gain() {
        return gain;
    }

    public static void setGain(float value) {
        gain = Math.max(0F, Math.min(20F, value));
    }

    public static float radius() {
        return radius;
    }

    public static void setRadius(float value) {
        radius = Math.max(0.25F, Math.min(4F, value));
    }

    public static float test() {
        return test;
    }

    public static void setTest(float value) {
        test = Math.max(0F, Math.min(1F, value));
    }

    public static boolean depthTest() {
        return depthTest;
    }

    public static void setDepthTest(boolean value) {
        depthTest = value;
    }

    public static float margin() {
        return margin;
    }

    public static void setMargin(float value) {
        margin = Math.max(0.05F, Math.min(20F, value));
    }

    public static void reset() {
        gain = DEFAULT_GAIN;
        radius = DEFAULT_RADIUS;
        test = 0;
        depthTest = true;
        margin = 1F;
    }
}
