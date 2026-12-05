package dev.mirny.zarya.client;

import java.util.Random;

public final class CblDeaths {
    public static final int COUNT = 8;
    static final double START = 16;
    static final double FLICKER_FOR = 4;
    static final double FIRST_DEATH = 24;
    static final double LAST_DEATH = 54;
    private static final double SLOTS = 14;
    private static final double IDLE_CHANCE = 0.04;
    private static final double DYING_CHANCE = 0.85;

    private static final double[] DEATH = new double[COUNT];

    static {
        int[] rank = new int[COUNT];
        for (int i = 0; i < COUNT; i++) rank[i] = i;
        Random random = new Random(0x1CB1);
        for (int i = COUNT - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = rank[i];
            rank[i] = rank[j];
            rank[j] = t;
        }
        double step = (LAST_DEATH - FIRST_DEATH) / (COUNT - 1);
        for (int i = 0; i < COUNT; i++) DEATH[i] = FIRST_DEATH + rank[i] * step;
    }

    private CblDeaths() {
    }

    public static double death(int laser) {
        return DEATH[laser];
    }

    public static boolean dead(int laser, double age) {
        return age >= DEATH[laser];
    }

    public static boolean on(int laser, double age) {
        if (!(age > START)) return true;
        double death = DEATH[laser];
        if (age >= death) return false;
        double u = Math.max(0, Math.min(1, (age - (death - FLICKER_FOR)) / FLICKER_FOR));
        double chance = IDLE_CHANCE + (DYING_CHANCE - IDLE_CHANCE) * u * u;
        return MrsaStrips.random((int) Math.floor(age * SLOTS), 1000 + laser) >= chance;
    }
}
