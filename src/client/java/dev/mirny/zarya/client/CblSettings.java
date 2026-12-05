package dev.mirny.zarya.client;

public final class CblSettings {
    public static final float DEFAULT_SCALE = 1F;
    public static final float DEFAULT_BLOOM = 1F;

    private static volatile float scale = DEFAULT_SCALE;
    private static volatile float bloom = DEFAULT_BLOOM;
    private static volatile float testPower = -1F;
    private static volatile float testHeat;

    private CblSettings() {
    }

    public static float scale() {
        return scale;
    }

    public static void setScale(float value) {
        scale = Math.max(0.1F, Math.min(5F, value));
    }

    public static float bloom() {
        return bloom;
    }

    public static void setBloom(float value) {
        bloom = Math.max(0F, Math.min(5F, value));
    }

    public static float testPower() {
        return testPower;
    }

    public static float testHeat() {
        return testHeat;
    }

    public static void setTest(float power, float heat) {
        testPower = Math.max(0F, Math.min(100F, power));
        testHeat = Math.max(0F, Math.min(100F, heat));
    }

    public static void clearTest() {
        testPower = -1F;
        testHeat = 0F;
    }

    public static void reset() {
        scale = DEFAULT_SCALE;
        bloom = DEFAULT_BLOOM;
        clearTest();
    }
}
