package dev.mirny.zarya.common;

import java.util.List;

public final class CyclotronRecipes {
    public static final double AMBIENT = 300;
    public static final double RANGE = 5400;
    public static final double COOLING = 0.8;
    public static final double TAU = 2.5;
    public static final int LEVELS = 5;
    public static final int CELLS_PER_BATCH = 3;

    public record Phase(String name, double seconds, double grace, double low, double high) {
    }

    public record Recipe(CellType type, String name, double requiredMw, double strayLimit, double lockout, List<Phase> phases) {
        public double seconds() {
            double sum = 0;
            for (Phase p : phases) sum += p.seconds();
            return sum;
        }
    }

    private static final Recipe STABLE = new Recipe(CellType.STABLE, "STABLE CELL", 0, 6, 0, List.of(
            new Phase("SPIN-UP", 30, 10, 1300, 2000),
            new Phase("ENRICH", 30, 10, 2700, 3400),
            new Phase("SETTLE", 30, 10, 600, 1200)));

    private static final Recipe NORMAL = new Recipe(CellType.NORMAL, "NORMAL CELL", 1000, 4, 120, List.of(
            new Phase("INJECT", 18, 8, 1500, 1900),
            new Phase("SPLIT", 18, 8, 2400, 2800),
            new Phase("SOAK", 18, 6, 2900, 3100),
            new Phase("FUSE", 18, 8, 4200, 4700),
            new Phase("QUENCH", 18, 8, 700, 1000)));

    private static final Recipe REACTIVE = new Recipe(CellType.REACTIVE, "REACTIVE CELL", 2500, 2.5, 0, List.of(
            new Phase("PRIME", 15, 7, 1300, 1450),
            new Phase("IONISE", 15, 7, 2400, 2650),
            new Phase("CRACK", 15, 7, 3450, 3650),
            new Phase("BOMBARD", 15, 7, 5550, 5800),
            new Phase("TEMPER", 15, 7, 4560, 4680),
            new Phase("FREEZE", 15, 7, 300, 600)));

    private CyclotronRecipes() {
    }

    public static Recipe of(CellType type) {
        return switch (type) {
            case STABLE -> STABLE;
            case NORMAL -> NORMAL;
            case REACTIVE -> REACTIVE;
        };
    }

    public static double equilibrium(int beam, int coolant) {
        double b = beam / (double) (LEVELS - 1);
        double c = coolant / (double) (LEVELS - 1);
        return AMBIENT + RANGE * b * (1 - COOLING * c);
    }
}
