package dev.mirny.zarya.panel;

public final class Deck {
    public static final int BLOCKS = 3;
    public static final float WIDTH = BLOCKS * 16F;
    public static final float Y0 = 9.5F;
    public static final float ANGLE_DEGREES = 14F;
    public static final float SIN = (float) Math.sin(Math.toRadians(ANGLE_DEGREES));
    public static final float COS = (float) Math.cos(Math.toRadians(ANGLE_DEGREES));
    public static final float LENGTH = 16.25F;

    private Deck() {
    }

    public static float a(float x) {
        return WIDTH - x;
    }

    public static float b(float y, float z) {
        return (y - Y0) * SIN + z * COS;
    }

    public static float heightAt(float z) {
        return Y0 + z * SIN / COS;
    }
}
