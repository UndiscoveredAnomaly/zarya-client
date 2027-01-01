package dev.mirny.zarya.common;

public record ExplosionSize(int devastation, int heavy, int light) {
    private static final int VIEW_BLOCKS = 5;

    public static int range(int power) {
        return (int) Math.floor(Math.sqrt(2.0 * power));
    }

    public static ExplosionSize of(int power) {
        int range = range(power);
        return new ExplosionSize(range / 4, range / 2, range);
    }

    public int max() {
        return Math.max(devastation, Math.max(heavy, light));
    }

    public int nearBlocks() {
        return max() + VIEW_BLOCKS;
    }

    public int farBlocks() {
        return heavy * 15 + devastation * 20;
    }

    public int creakPercent() {
        return Math.min(100, devastation * 30 + heavy * 5);
    }
}
