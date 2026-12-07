package dev.mirny.zarya.common;

public enum Grade {
    Z("Z"), F("F"), D("D"), C("C"), B("B"), A("A"), S("S");

    public final String letter;

    Grade(String letter) {
        this.letter = letter;
    }

    public static Grade of(long dollars) {
        if (dollars >= ShiftRules.GRADE_S) return S;
        if (dollars >= ShiftRules.GRADE_A) return A;
        if (dollars >= ShiftRules.GRADE_B) return B;
        if (dollars >= ShiftRules.GRADE_C) return C;
        if (dollars >= ShiftRules.GRADE_D) return D;
        return F;
    }

    public static Grade byOrdinal(int ordinal) {
        Grade[] all = values();
        return ordinal < 0 || ordinal >= all.length ? F : all[ordinal];
    }
}
