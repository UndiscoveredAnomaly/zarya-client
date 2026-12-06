package dev.mirny.zarya.common;

import java.util.Random;

public final class CblDeathTimes {
    public static final int COUNT = 8;
    public static final double FIRST_DEATH = 24;
    public static final double LAST_DEATH = 54;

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

    private CblDeathTimes() {
    }

    public static double death(int laser) {
        return DEATH[laser];
    }

    public static boolean dead(int laser, double age) {
        return age >= DEATH[laser];
    }
}
