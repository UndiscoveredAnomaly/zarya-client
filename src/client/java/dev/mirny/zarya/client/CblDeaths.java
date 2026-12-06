package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CblDeathTimes;

public final class CblDeaths {
    public static final int COUNT = CblDeathTimes.COUNT;
    static final double START = 16;
    static final double FLICKER_FOR = 4;
    static final double FIRST_DEATH = CblDeathTimes.FIRST_DEATH;
    static final double LAST_DEATH = CblDeathTimes.LAST_DEATH;
    private static final double SLOTS = 14;
    private static final double IDLE_CHANCE = 0.04;
    private static final double DYING_CHANCE = 0.85;

    private CblDeaths() {
    }

    public static double death(int laser) {
        return CblDeathTimes.death(laser);
    }

    public static boolean dead(int laser, double age) {
        return CblDeathTimes.dead(laser, age);
    }

    public static boolean on(int laser, double age) {
        if (!(age > START)) return true;
        double death = CblDeathTimes.death(laser);
        if (age >= death) return false;
        double u = Math.max(0, Math.min(1, (age - (death - FLICKER_FOR)) / FLICKER_FOR));
        double chance = IDLE_CHANCE + (DYING_CHANCE - IDLE_CHANCE) * u * u;
        return MrsaStrips.random((int) Math.floor(age * SLOTS), 1000 + laser) >= chance;
    }
}
