package dev.mirny.zarya.client;

public record MrsaExhaustBudget(float smoke, float fire, float size) {
    public static final int CAPACITY = 16384;
    public static final float BUDGET = 14000;
    public static final float SMOKE_LIFE = 40;
    public static final float FIRE_LIFE = 20;
    public static final float MAX_SIZE = 4;

    public static MrsaExhaustBudget of(float smoke, float fire, int exhausts) {
        float wanted = Math.max(1, exhausts) * (smoke * SMOKE_LIFE + fire * FIRE_LIFE);
        if (wanted <= BUDGET) return new MrsaExhaustBudget(smoke, fire, 1);
        float keep = BUDGET / wanted;
        return new MrsaExhaustBudget(smoke * keep, fire * keep, Math.min(MAX_SIZE, (float) (1 / Math.sqrt(keep))));
    }
}
