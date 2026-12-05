package dev.mirny.zarya.client;

import dev.mirny.zarya.common.ReactorConstants;

public final class CoreSettings {
    public static final float DEFAULT_RADIUS = 5F;
    public static final float DEFAULT_RIM = 2.5F;
    public static final float DEFAULT_BLOOM = 1F;
    public static final float DEFAULT_FIELD_RADIUS = 0F;
    public static final float DEFAULT_FIELD_WIDTH = 3.2F;
    public static final int DEFAULT_MOTES = 140;
    public static final float DEFAULT_MOTE_RADIUS = 30F;
    public static final float DEFAULT_EJECTA = 1F;

    public static final float DEFAULT_RING_RATE = CoreRings.DEFAULT_RATE;
    public static final float DEFAULT_RING_SPEED = CoreRings.DEFAULT_SPEED;
    public static final float DEFAULT_DISK_SPEED = 1F;
    public static final float DEFAULT_SPIN = 0F;
    public static final int RINGS_AUTO = -1;
    public static final int RINGS_OFF = 0;
    public static final int RINGS_ON = 1;

    private static volatile float radius = DEFAULT_RADIUS;
    private static volatile float rim = DEFAULT_RIM;
    private static volatile float bloom = DEFAULT_BLOOM;
    private static volatile float fieldRadius = DEFAULT_FIELD_RADIUS;
    private static volatile float fieldWidth = DEFAULT_FIELD_WIDTH;
    private static volatile boolean field = true;
    private static volatile int motes = DEFAULT_MOTES;
    private static volatile float moteRadius = DEFAULT_MOTE_RADIUS;
    private static volatile float ejecta = DEFAULT_EJECTA;
    private static volatile float lens = 1F;
    private static volatile float lensSteps = 260F;
    private static volatile float spin = DEFAULT_SPIN;
    private static volatile float lensScale = 0.5F;
    private static volatile float horizon = 1F;
    private static volatile float disk = 1F;
    private static volatile float diskSpeed = DEFAULT_DISK_SPEED;
    private static volatile float flare = 1F;
    private static volatile float flareSize = 1F;
    private static volatile float test = -1F;
    private static volatile double clock = Double.NaN;
    private static volatile float ringRate = DEFAULT_RING_RATE;
    private static volatile float ringSpeed = DEFAULT_RING_SPEED;
    private static volatile int rings = RINGS_AUTO;

    private CoreSettings() {
    }

    public static float radius() {
        return radius;
    }

    public static void setRadius(float value) {
        radius = Math.max(1F, Math.min(16F, value));
    }

    public static float rim() {
        return rim;
    }

    public static void setRim(float value) {
        rim = Math.max(0.5F, Math.min(8F, value));
    }

    public static float bloom() {
        return bloom;
    }

    public static void setBloom(float value) {
        bloom = Math.max(0F, Math.min(5F, value));
    }

    public static float fieldRadius() {
        return fieldRadius;
    }

    public static float fieldWidth() {
        return fieldWidth;
    }

    public static void setField(float radius, float width) {
        fieldRadius = Math.max(0F, Math.min(60F, radius));
        fieldWidth = Math.max(0.5F, Math.min(12F, width));
    }

    public static boolean field() {
        return field;
    }

    public static void setFieldOn(boolean value) {
        field = value;
    }

    public static int motes() {
        return motes;
    }

    public static float moteRadius() {
        return moteRadius;
    }

    public static void setMotes(int count, float radius) {
        motes = Math.max(0, Math.min(1000, count));
        moteRadius = Math.max(8F, Math.min(100F, radius));
    }

    public static float flare() {
        return flare;
    }

    public static float flareSize() {
        return flareSize;
    }

    public static void setFlare(float strength, float size) {
        flare = Math.max(0F, Math.min(3F, strength));
        flareSize = Math.max(0.2F, Math.min(3F, size));
    }

    public static float ejecta() {
        return ejecta;
    }

    public static float lens() {
        return lens;
    }

    public static float spin() {
        return spin;
    }

    public static void setSpin(float value) {
        spin = Math.max(0F, Math.min(0.99F, value));
    }

    public static float lensSteps() {
        return lensSteps;
    }

    public static float lensScale() {
        return lensScale;
    }

    public static void setLens(float strength, float steps, float scale) {
        lens = Math.max(0F, Math.min(2F, strength));
        lensSteps = Math.max(40F, Math.min(400F, steps));
        lensScale = Math.max(0.2F, Math.min(1F, scale));
    }

    public static float horizon() {
        return horizon;
    }

    public static void setHorizon(float blocks) {
        horizon = Math.max(0.2F, Math.min(6F, blocks));
    }

    public static float disk() {
        return disk;
    }

    public static void setDisk(float value) {
        disk = Math.max(0F, Math.min(5F, value));
    }

    public static float diskSpeed() {
        return diskSpeed;
    }

    public static void setDiskSpeed(float value) {
        diskSpeed = Math.max(0F, Math.min(20F, value));
    }

    public static void setEjecta(float value) {
        ejecta = Math.max(0F, Math.min(5F, value));
    }

    public static float ringRate() {
        return ringRate;
    }

    public static float ringSpeed() {
        return ringSpeed;
    }

    public static void setRings(float rate, float speed) {
        ringSpeed = Math.max(1F, Math.min(40F, speed));
        ringRate = Math.max(1F, Math.min(Math.min(30F, CoreRings.MAX_PER_SIDE * ringSpeed / CoreRings.TRAVEL), rate));
    }

    public static int rings() {
        return rings;
    }

    public static void setRingsMode(int mode) {
        rings = mode;
    }

    public static float test() {
        return test;
    }

    public static void setTest(float value) {
        test = Math.max(0F, Math.min(CoreLook.MAX_UNREST, value));
    }

    public static void clearTest() {
        test = -1F;
    }

    public static double clock() {
        return clock;
    }

    public static void setClock(double seconds) {
        clock = Math.max(0, Math.min(dev.mirny.zarya.common.ReactorConstants.P4_LENGTH, seconds));
    }

    public static void clearClock() {
        clock = Double.NaN;
    }

    public static void reset() {
        clock = Double.NaN;
        radius = DEFAULT_RADIUS;
        rim = DEFAULT_RIM;
        bloom = DEFAULT_BLOOM;
        fieldRadius = DEFAULT_FIELD_RADIUS;
        fieldWidth = DEFAULT_FIELD_WIDTH;
        field = true;
        motes = DEFAULT_MOTES;
        moteRadius = DEFAULT_MOTE_RADIUS;
        ejecta = DEFAULT_EJECTA;
        flare = 1F;
        flareSize = 1F;
        ringRate = DEFAULT_RING_RATE;
        ringSpeed = DEFAULT_RING_SPEED;
        lens = 1F;
        lensSteps = 260F;
        spin = DEFAULT_SPIN;
        lensScale = 0.5F;
        horizon = 1F;
        disk = 1F;
        diskSpeed = DEFAULT_DISK_SPEED;
        rings = RINGS_AUTO;
        clearTest();
    }
}
