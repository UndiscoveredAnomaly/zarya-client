package dev.mirny.zarya.common;

public enum Phase {
    OFFLINE("OFFLINE"),
    STARTUP("STARTUP"),
    STALL("REACTION STALL"),
    LOW_POWER("LOW POWER"),
    STABLE("STABLE"),
    HIGH_POWER("HIGH POWER"),
    OVERHEAT("OVERHEAT"),
    CRITICAL("CRITICAL");

    public final String display;

    Phase(String display) {
        this.display = display;
    }
}
