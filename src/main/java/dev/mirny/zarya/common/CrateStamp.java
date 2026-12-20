package dev.mirny.zarya.common;

public enum CrateStamp {
    NONE, GRANTED, DENIED;

    public static final int SALE = 200;
    public static final int SALE_CHECKED = 400;

    public static CrateStamp byOrdinal(int i) {
        CrateStamp[] all = values();
        return i >= 0 && i < all.length ? all[i] : NONE;
    }

    public boolean correctFor(CrateLabel label) {
        return this == GRANTED && !label.wrong() || this == DENIED && label.wrong();
    }

    public int sale(CrateLabel label) {
        return this != NONE && correctFor(label) ? SALE_CHECKED : SALE;
    }
}
