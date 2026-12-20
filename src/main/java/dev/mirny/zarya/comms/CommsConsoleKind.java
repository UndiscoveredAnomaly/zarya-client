package dev.mirny.zarya.comms;

import java.util.Locale;

public enum CommsConsoleKind {
    BRIDGE("bridge", "Communications Console", "COMMUNICATIONS"),
    PERSONNEL("personnel", "Personnel Console", "PERSONNEL"),
    REACTOR("reactor", "Reactor Operations Console", "REACTOR OPERATIONS"),
    ENGINEERING("engineering", "Engineering Console", "ENGINEERING"),
    SECURITY("security", "Security Console", "SECURITY"),
    RESEARCH("research", "Research Console", "RESEARCH"),
    MEDICAL("medical", "Medical Console", "MEDICAL"),
    REQUISITIONS("requisitions", "Requisitions Console", "REQUISITIONS"),
    IDENTIFICATION("identification", "Identification Console", "IDENTIFICATION"),
    TRIM("trim", "ID Trim Machine", "ID TRIM");

    private final String id;
    private final String display;
    private final String title;

    CommsConsoleKind(String id, String display, String title) {
        this.id = id;
        this.display = display;
        this.title = title;
    }

    public String blockId() {
        return "comms_console_" + id;
    }

    public String modelId() {
        return "console_" + id;
    }

    public String display() {
        return display;
    }

    public String title() {
        return title;
    }

    public boolean bridge() {
        return this == BRIDGE;
    }

    public boolean identity() {
        return this == IDENTIFICATION || this == TRIM;
    }

    public boolean requisitions() {
        return this == REQUISITIONS;
    }

    public boolean twoSlots() {
        return this == IDENTIFICATION;
    }

    public dev.mirny.zarya.access.AccessFlag requiredFlag() {
        return switch (this) {
            case TRIM -> null;
            case IDENTIFICATION -> dev.mirny.zarya.access.AccessFlag.XO;
            case REQUISITIONS -> dev.mirny.zarya.access.AccessFlag.SUPPLY_CONSOLE;
            default -> dev.mirny.zarya.access.AccessFlag.COMMUNICATIONS;
        };
    }

    public static CommsConsoleKind byOrdinal(int ordinal) {
        CommsConsoleKind[] all = values();
        return all[Math.floorMod(ordinal, all.length)];
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
