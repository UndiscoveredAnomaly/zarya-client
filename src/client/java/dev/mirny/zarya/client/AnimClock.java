package dev.mirny.zarya.client;

public final class AnimClock {
    static final long SCREEN_WRAP_TICKS = 24L * 60 * 60 * 20;

    private AnimClock() {
    }

    public static double ticks(long gameTime, float partialTick) {
        return gameTime + (double) partialTick;
    }

    public static double seconds(long gameTime, float partialTick) {
        return ticks(gameTime, partialTick) / 20.0;
    }

    public static float screenSeconds(long gameTime, float partialTick) {
        return (float) seconds(Math.floorMod(gameTime, SCREEN_WRAP_TICKS), partialTick);
    }
}
