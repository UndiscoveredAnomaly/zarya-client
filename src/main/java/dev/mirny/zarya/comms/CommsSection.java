package dev.mirny.zarya.comms;

public enum CommsSection {
    SURFACE("Surface"),
    SUPPLY("Supply"),
    RESIDENTIAL("Residential"),
    ADMINISTRATION("Administration"),
    RND("R&D"),
    ENGINEERING("Engineering"),
    REACTOR_CONTROL("Reactor Control Center");

    private final String label;

    CommsSection(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public static int all() {
        return (1 << values().length) - 1;
    }

    public static boolean locked(int mask, CommsSection section) {
        return (mask & section.bit()) != 0;
    }
}
