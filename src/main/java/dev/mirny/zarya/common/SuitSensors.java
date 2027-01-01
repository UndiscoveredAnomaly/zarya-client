package dev.mirny.zarya.common;

public enum SuitSensors {
    OFF("Off", "Shows only your name and job."),
    STATE("State", "Shows your heart line."),
    VITALS("Vitals", "Shows your damage."),
    COORDINATES("Coordinates", "Shows your zone and position.");

    public static final SuitSensors DEFAULT = COORDINATES;

    private final String label;
    private final String tooltip;

    SuitSensors(String label, String tooltip) {
        this.label = label;
        this.tooltip = tooltip;
    }

    public String label() {
        return label;
    }

    public String tooltip() {
        return tooltip;
    }

    public boolean shows(SuitSensors level) {
        return ordinal() >= level.ordinal();
    }

    public static SuitSensors byName(String name) {
        for (SuitSensors mode : values()) if (mode.name().equals(name)) return mode;
        return DEFAULT;
    }
}
