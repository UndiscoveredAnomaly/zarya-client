package dev.mirny.zarya.common;

import java.util.Random;

public record CrateLabel(int shift, int order, String contents, int fault) {
    public static final int NONE = 0;
    public static final int SHIFT = 1;
    public static final int ORDER = 2;
    public static final int CONTENTS = 3;
    public static final double FAULT_CHANCE = 1.0 / 3.0;
    public static final CrateLabel BLANK = new CrateLabel(0, 0, "", NONE);

    public boolean wrong() {
        return fault != NONE;
    }

    public String shiftLine() {
        return "SHIFT " + String.format("%04d", shift);
    }

    public String orderLine() {
        return "ORDER " + String.format("%04d", order);
    }

    public String contentsLine() {
        return contents;
    }

    public static CrateLabel roll(Random rng, int shift, int order, RequisitionItem item, double chance) {
        String real = item.crateLabel();
        if (rng.nextDouble() >= chance) return new CrateLabel(shift, order, real, NONE);
        int fault = 1 + rng.nextInt(3);
        return switch (fault) {
            case SHIFT -> new CrateLabel(wrongShift(rng, shift), order, real, SHIFT);
            case ORDER -> new CrateLabel(shift, wrongOrder(rng, order), real, ORDER);
            default -> new CrateLabel(shift, order, decoy(rng, item), CONTENTS);
        };
    }

    static String decoy(Random rng, RequisitionItem item) {
        RequisitionItem pick;
        do {
            pick = RequisitionItem.at(rng.nextInt(RequisitionItem.values().length));
        } while (pick == item);
        return pick.crateLabel();
    }

    static int wrongShift(Random rng, int shift) {
        int pick;
        do {
            pick = Math.max(1, shift - 3 + rng.nextInt(7));
        } while (pick == shift);
        return pick;
    }

    static int wrongOrder(Random rng, int order) {
        int pick;
        do {
            pick = Math.max(1, order - 4 + rng.nextInt(9));
        } while (pick == order);
        return pick;
    }
}
