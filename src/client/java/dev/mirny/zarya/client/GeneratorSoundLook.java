package dev.mirny.zarya.client;

final class GeneratorSoundLook {
    static final int STARTUP_TICKS = 170;
    static final int JOIN_TICKS = 20;
    static final int RESUME_TICKS = 10;
    static final int RELEASE_TICKS = 6;

    private GeneratorSoundLook() {
    }

    static float loop(int age, boolean afterStartup) {
        double t = afterStartup ? (age - (STARTUP_TICKS - JOIN_TICKS)) / (double) JOIN_TICKS : age / (double) RESUME_TICKS;
        return (float) Math.sin(Math.max(0, Math.min(1, t)) * Math.PI / 2);
    }

    static float release(int ticks) {
        return Math.max(0, 1 - ticks / (float) RELEASE_TICKS);
    }
}
