package dev.mirny.zarya.client;

import java.util.Random;

public final class MrsaStrips {
    public static final int COUNT = 32;

    static final double FLICKER_FOR = 1.5;
    static final double START = -10;
    static final double FIRST_DEATH = START + FLICKER_FOR;
    static final double LAST_DEATH = 10;
    private static final double SLOTS = 20;
    private static final double IDLE_CHANCE = 0.05;
    private static final double DYING_CHANCE = 0.9;

    public static final int ARRAYS = 4;

    private static final double[][] DEATH = new double[ARRAYS][COUNT];

    static {
        double step = (LAST_DEATH - FIRST_DEATH) / (COUNT - 1);
        for (int a = 0; a < ARRAYS; a++) {
            int[] rank = new int[COUNT];
            for (int i = 0; i < COUNT; i++) rank[i] = i;
            Random random = new Random(0x2A + 7919L * a);
            for (int i = COUNT - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int t = rank[i];
                rank[i] = rank[j];
                rank[j] = t;
            }
            for (int i = 0; i < COUNT; i++) DEATH[a][i] = FIRST_DEATH + rank[i] * step;
        }
    }

    private MrsaStrips() {
    }

    public static boolean filled(int strip, double fill) {
        int pairs = (int) Math.floor(fill * COUNT / 2 + 1e-6);
        return Math.abs(2 * strip - (COUNT - 1)) < 2 * pairs;
    }

    public static double death(int array, int strip) {
        return DEATH[array][strip];
    }

    public static boolean on(int array, int strip, double age) {
        if (age < START) return true;
        double death = DEATH[array][strip];
        if (age >= death) return false;
        double u = Math.max(0, Math.min(1, (age - (death - FLICKER_FOR)) / FLICKER_FOR));
        double chance = IDLE_CHANCE + (DYING_CHANCE - IDLE_CHANCE) * u * u;
        return random((int) Math.floor(age * SLOTS), array * COUNT + strip) >= chance;
    }

    static double random(int slot, int strip) {
        int h = slot * 0x9E3779B1 ^ (strip + 1) * 0x85EBCA6B;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        h *= 0x297A2D39;
        h ^= h >>> 15;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }
}
