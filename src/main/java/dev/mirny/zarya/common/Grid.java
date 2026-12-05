package dev.mirny.zarya.common;

public enum Grid {
    NONE("NONE"), EXTERNAL("EXTERNAL"), PRIMARY("PRIMARY"), AUXILIARY("AUXILIARY");

    public final String display;

    Grid(String display) {
        this.display = display;
    }

    public static Grid byOrdinal(int i) {
        Grid[] all = values();
        return i >= 0 && i < all.length ? all[i] : NONE;
    }

    public static Grid byName(String name) {
        for (Grid g : values()) if (g.name().equalsIgnoreCase(name)) return g;
        return null;
    }

    public boolean capped() {
        return this == EXTERNAL || this == AUXILIARY;
    }
}
