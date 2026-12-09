package dev.mirny.zarya.common;

import java.util.List;

public final class CyclotronRecipes {
    public static final double AMBIENT = 300;
    public static final double MAX = 6000;
    public static final double HEAT_PER_STEP = 150;
    public static final int LEVELS = 5;
    public static final int CELLS_PER_BATCH = 3;

    public record Phase(String name, double seconds, double grace, double low, double high) {
    }

    public record Recipe(CellType type, String name, double requiredMw, double strayLimit, double lockout, boolean faults, List<Phase> phases) {
        public double seconds() {
            double sum = 0;
            for (Phase p : phases) sum += p.seconds();
            return sum;
        }
    }

    private static final Recipe STABLE = new Recipe(CellType.STABLE, "STABLE CELL", 0, 6, 0, false, List.of(
            new Phase("SPIN-UP", 30, 10, 1300, 2000),
            new Phase("ENRICH", 30, 10, 2700, 3400),
            new Phase("SETTLE", 30, 10, 600, 1200)));

    private static final Recipe NORMAL = new Recipe(CellType.NORMAL, "NORMAL CELL", 1000, 4, 120, false, List.of(
            new Phase("INJECT", 18, 8, 1500, 1900),
            new Phase("SPLIT", 18, 8, 2400, 2800),
            new Phase("SOAK", 18, 6, 2900, 3100),
            new Phase("FUSE", 18, 8, 4200, 4700),
            new Phase("QUENCH", 18, 8, 700, 1000)));

    private static final Recipe REACTIVE = new Recipe(CellType.REACTIVE, "REACTIVE CELL", 2500, 2.5, 0, true, List.of(
            new Phase("PRIME", 15, 7, 1300, 1450),
            new Phase("IONISE", 15, 7, 2400, 2650),
            new Phase("CRACK", 15, 7, 3450, 3650),
            new Phase("BOMBARD", 15, 7, 5550, 5800),
            new Phase("TEMPER", 15, 7, 4560, 4680),
            new Phase("FREEZE", 15, 7, 300, 600)));

    private static final Recipe REPROCESSED = new Recipe(CellType.REPROCESSED, "REPROCESSED CELL", 0, 8, 0, false, List.of(
            new Phase("REWARM", 30, 12, 1000, 1900),
            new Phase("REFINE", 30, 12, 2300, 3200),
            new Phase("REST", 30, 12, 500, 1300)));

    private static final Recipe BUFFERED = new Recipe(CellType.BUFFERED, "BUFFERED CELL", 1000, 4, 120, false, List.of(
            new Phase("PREHEAT", 25, 10, 1400, 1900),
            new Phase("DAMPEN", 20, 8, 2600, 3000),
            new Phase("ANNEAL", 25, 9, 3300, 3700),
            new Phase("RELAX", 20, 8, 800, 1200)));

    private static final Recipe SPLIT = new Recipe(CellType.SPLIT, "SPLIT CELL", 2000, 3, 120, false, List.of(
            new Phase("CHARGE", 18, 8, 1800, 2150),
            new Phase("CLEAVE", 18, 8, 4300, 4600),
            new Phase("DRAIN", 18, 8, 1000, 1350),
            new Phase("REJOIN", 18, 8, 3500, 3800),
            new Phase("SEAL", 18, 8, 700, 1000)));

    private static final Recipe OVERDRIVE = new Recipe(CellType.OVERDRIVE, "OVERDRIVE CELL", 3000, 2.5, 0, true, List.of(
            new Phase("SPOOL", 15, 7, 1600, 1820),
            new Phase("REV", 15, 7, 2900, 3100),
            new Phase("LOAD", 15, 7, 3900, 4050),
            new Phase("SURGE", 15, 7, 4900, 5100),
            new Phase("REDLINE", 15, 7, 5700, 5850),
            new Phase("BLEED", 15, 7, 4000, 4180),
            new Phase("VENT", 15, 7, 2300, 2500)));

    private static final Recipe CRITICAL = new Recipe(CellType.CRITICAL, "CRITICAL CELL", 4000, 2, 0, true, List.of(
            new Phase("IGNITE", 15, 6, 1700, 1900),
            new Phase("CASCADE", 15, 6, 3200, 3380),
            new Phase("AMPLIFY", 15, 6, 4500, 4680),
            new Phase("RUNAWAY", 15, 6, 5700, 5850),
            new Phase("DISSIPATE", 15, 6, 3200, 3370),
            new Phase("REBOUND", 15, 6, 4400, 4560),
            new Phase("OVERLOAD", 15, 6, 5500, 5660),
            new Phase("DECAY", 15, 6, 3000, 3180),
            new Phase("TAPER", 15, 6, 1600, 1780),
            new Phase("QUIESCE", 15, 6, 500, 660)));

    private CyclotronRecipes() {
    }

    public static Recipe of(CellType type) {
        return switch (type) {
            case STABLE -> STABLE;
            case NORMAL -> NORMAL;
            case REACTIVE -> REACTIVE;
            case REPROCESSED -> REPROCESSED;
            case BUFFERED -> BUFFERED;
            case SPLIT -> SPLIT;
            case OVERDRIVE -> OVERDRIVE;
            case CRITICAL -> CRITICAL;
        };
    }

    public static CellType mix(int a, int b, int c) {
        int stable = 0, normal = 0, reactive = 0;
        for (int cell : new int[] {a, b, c}) {
            if (cell == CellType.STABLE.ordinal()) stable++;
            else if (cell == CellType.NORMAL.ordinal()) normal++;
            else if (cell == CellType.REACTIVE.ordinal()) reactive++;
            else return CellType.REPROCESSED;
        }
        if (stable == 2 && normal == 1) return CellType.BUFFERED;
        if (stable == 1 && normal == 1 && reactive == 1) return CellType.SPLIT;
        if (normal == 2 && reactive == 1) return CellType.OVERDRIVE;
        if (reactive == 3) return CellType.CRITICAL;
        return CellType.REPROCESSED;
    }

    public static double rate(int beam, int coolant) {
        return HEAT_PER_STEP * (beam - coolant);
    }
}
