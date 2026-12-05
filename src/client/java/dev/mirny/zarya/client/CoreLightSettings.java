package dev.mirny.zarya.client;

public final class CoreLightSettings {
    public static final float DEFAULT_GAIN = 5F;
    public static final float DEFAULT_RANGE = 65F;
    public static final float DEFAULT_FLOOR = 0.45F;
    public static final float DEFAULT_PEAK = 1.8F;
    public static final float DEFAULT_VOLUME = 1F;
    public static final float DEFAULT_HAZE = CoreLightMath.HAZE;
    public static final int DEFAULT_STEPS = 28;
    public static final float DEFAULT_FALLOFF = 1F;
    public static final float DEFAULT_REACH = 0.85F;
    public static final float DEFAULT_CLEAR = 30F;
    public static final float DEFAULT_VOLUME_PEAK = 1F;
    public static final float DEFAULT_DISK_GAIN = 0.04F;
    public static final float DEFAULT_AIR_SHARE = 0.4F;
    public static final int DEFAULT_RAYS = 32;
    public static final float DEFAULT_SOFTNESS = 3F;

    public enum Volume { AUTO, ON, OFF }

    private static volatile boolean enabled = true;
    private static volatile float gain = DEFAULT_GAIN;
    private static volatile float range = DEFAULT_RANGE;
    private static volatile float floor = DEFAULT_FLOOR;
    private static volatile float peak = DEFAULT_PEAK;
    private static volatile Volume volume = Volume.AUTO;
    private static volatile float volumeGain = DEFAULT_VOLUME;
    private static volatile float haze = DEFAULT_HAZE;
    private static volatile int steps = DEFAULT_STEPS;
    private static volatile float falloff = DEFAULT_FALLOFF;
    private static volatile float reach = DEFAULT_REACH;
    private static volatile float clear = DEFAULT_CLEAR;
    private static volatile float volumePeak = DEFAULT_VOLUME_PEAK;
    private static volatile float diskGain = DEFAULT_DISK_GAIN;
    private static volatile float airShare = DEFAULT_AIR_SHARE;
    private static volatile int rays = DEFAULT_RAYS;
    private static volatile float softness = DEFAULT_SOFTNESS;
    private static volatile boolean upsample = true;
    private static volatile int debug;

    private CoreLightSettings() {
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
        gain = Math.max(0F, Math.min(20F, value));
    }

    public static float range() {
        return range;
    }

    public static void setRange(float value) {
        range = Math.max(4F, Math.min(75F, value));
    }

    public static float floor() {
        return floor;
    }

    public static void setFloor(float value) {
        floor = Math.max(0F, Math.min(1F, value));
    }

    public static float peak() {
        return peak;
    }

    public static void setPeak(float value) {
        peak = Math.max(0.5F, Math.min(6F, value));
    }

    public static Volume volume() {
        return volume;
    }

    public static void setVolume(Volume value) {
        volume = value;
    }

    public static float volumeGain() {
        return volumeGain;
    }

    public static void setVolumeGain(float value) {
        volumeGain = Math.max(0F, Math.min(4F, value));
    }

    public static float haze() {
        return haze;
    }

    public static void setHaze(float value) {
        haze = Math.max(0F, Math.min(1F, value));
    }

    public static int steps() {
        return steps;
    }

    public static void setSteps(int value) {
        steps = Math.max(8, Math.min(64, value));
    }

    public static float falloff() {
        return falloff;
    }

    public static void setFalloff(float value) {
        falloff = Math.max(0.5F, Math.min(2.5F, value));
    }

    public static float reach() {
        return reach;
    }

    public static void setReach(float value) {
        reach = Math.max(0.3F, Math.min(1F, value));
    }

    public static float clear() {
        return clear;
    }

    public static void setClear(float value) {
        clear = Math.max(0.5F, Math.min(40F, value));
    }

    public static float volumePeak() {
        return volumePeak;
    }

    public static void setVolumePeak(float value) {
        volumePeak = Math.max(0.1F, Math.min(8F, value));
    }

    public static float diskGain() {
        return diskGain;
    }

    public static void setDiskGain(float value) {
        diskGain = Math.max(0F, Math.min(2F, value));
    }

    public static float airShare() {
        return airShare;
    }

    public static void setAirShare(float value) {
        airShare = Math.max(0F, Math.min(1F, value));
    }

    public static int rays() {
        return rays;
    }

    public static void setRays(int value) {
        rays = Math.max(8, Math.min(128, value));
    }

    public static float softness() {
        return softness;
    }

    public static void setSoftness(float value) {
        softness = Math.max(0F, Math.min(8F, value));
    }

    public static boolean upsample() {
        return upsample;
    }

    public static void setUpsample(boolean value) {
        upsample = value;
    }

    public static int debug() {
        return debug;
    }

    public static void setDebug(int value) {
        debug = Math.max(0, Math.min(4, value));
    }

    public static float volumeAmount(float unrest, float disk, float lit) {
        if (volume == Volume.OFF) return 0F;
        if (volume == Volume.ON) return lit;
        return lit * (float) CoreLightMath.volumeLevel(unrest, disk, haze);
    }

    public static void reset() {
        enabled = true;
        gain = DEFAULT_GAIN;
        range = DEFAULT_RANGE;
        floor = DEFAULT_FLOOR;
        peak = DEFAULT_PEAK;
        volume = Volume.AUTO;
        volumeGain = DEFAULT_VOLUME;
        haze = DEFAULT_HAZE;
        steps = DEFAULT_STEPS;
        falloff = DEFAULT_FALLOFF;
        reach = DEFAULT_REACH;
        clear = DEFAULT_CLEAR;
        volumePeak = DEFAULT_VOLUME_PEAK;
        diskGain = DEFAULT_DISK_GAIN;
        airShare = DEFAULT_AIR_SHARE;
        rays = DEFAULT_RAYS;
        softness = DEFAULT_SOFTNESS;
        upsample = true;
        debug = 0;
    }
}
