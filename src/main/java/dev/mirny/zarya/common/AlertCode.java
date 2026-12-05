package dev.mirny.zarya.common;

import dev.mirny.zarya.common.Announcement.Level;

public enum AlertCode {
    GREEN("green", 0x5CE08A, Level.NOTICE, Tier.CALM, 0, "NORMAL OPERATIONS", Pattern.OFF, 0),
    BLUE("blue", 0x4D9BFF, Level.NOTICE, Tier.CALM, 0, "REACTOR STARTUP", Pattern.ROTATE, 4),
    YELLOW("yellow", 0xFFD400, Level.CAUTION, Tier.ALERT, 1, "MRSA DEGRADING", Pattern.ROTATE, 3),
    ORANGE("orange", 0xFF7A1A, Level.WARNING, Tier.ALERT, 2, "MRSA BELOW 50%", Pattern.ROTATE, 2),
    RED("red", 0xFF3B30, Level.CRITICAL, Tier.ALERT, 3, "PREPARE TO EVACUATE", Pattern.ROTATE, 1.2),
    BLACK("black", 0x0A0A0A, Level.CRITICAL, Tier.ALERT, 4, "CONTAINMENT LOST", Pattern.PULSE, 2),
    CYAN("cyan", 0x22D3EE, Level.CAUTION, Tier.ALERT, -1, "COOLANT FAULT", Pattern.STEADY, 0),
    GRAY("gray", 0x9AA3AD, Level.WARNING, Tier.ALERT, -1, "POWER LOST", Pattern.FLICKER, 0.9),
    VIOLET("violet", 0xB36BFF, Level.DANGER, Tier.ALERT, -1, "RADIOLOGICAL HAZARD", Pattern.PULSE, 3),
    WHITE("white", 0xF2F6FA, Level.NOTICE, Tier.NOTICE, -1, "ALL CLEAR", Pattern.STEADY, 0),
    GOLD("gold", 0xD9A21B, Level.NOTICE, Tier.NOTICE, -1, "INSPECTION IN PROGRESS", Pattern.STEADY, 0);

    public enum Tier { CALM, NOTICE, ALERT }

    public enum Pattern { OFF, ROTATE, PULSE, STEADY, FLICKER }

    private final String id;
    private final int rgb;
    private final Level level;
    private final Tier tier;
    private final int rank;
    private final String strip;
    private final Pattern pattern;
    private final double period;

    AlertCode(String id, int rgb, Level level, Tier tier, int rank, String strip, Pattern pattern, double period) {
        this.id = id;
        this.rgb = rgb;
        this.level = level;
        this.tier = tier;
        this.rank = rank;
        this.strip = strip;
        this.pattern = pattern;
        this.period = period;
    }

    public String id() {
        return id;
    }

    public String word() {
        return name();
    }

    public String title() {
        return "CODE " + name();
    }

    public int rgb() {
        return rgb;
    }

    public Level level() {
        return level;
    }

    public Tier tier() {
        return tier;
    }

    public boolean alert() {
        return tier == Tier.ALERT;
    }

    public boolean onLadder() {
        return rank >= 0;
    }

    public int rank() {
        return rank;
    }

    public boolean atLeast(AlertCode other) {
        return rank >= 0 && other.rank >= 0 && rank >= other.rank;
    }

    public String strip() {
        return strip;
    }

    public Pattern pattern() {
        return pattern;
    }

    public double period() {
        return period;
    }

    public int beaconRgb() {
        return this == BLACK ? 0xFF2020 : rgb;
    }

    public static AlertCode byId(String id) {
        for (AlertCode code : values()) if (code.id.equals(id)) return code;
        return null;
    }
}
