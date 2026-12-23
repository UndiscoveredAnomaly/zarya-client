package dev.mirny.zarya.common;

import dev.mirny.zarya.common.Announcement.Level;

public enum AlertCode {
    GREEN("green", 0x5CE08A, Level.NOTICE, Tier.CALM, 0, "NORMAL OPERATIONS", Pattern.OFF, 0),
    BLUE("blue", 0x4D9BFF, Level.NOTICE, Tier.CALM, 1, "HIGH ALERT / READINESS", Pattern.ROTATE, 4),
    AMBER("amber", 0xFFB000, Level.CAUTION, Tier.ALERT, 2, "PREPARE TO SHELTER OR EVACUATE", Pattern.ROTATE, 2.0),
    RED("red", 0xFF3B30, Level.WARNING, Tier.ALERT, 3, "SHELTER IN PLACE", Pattern.ROTATE, 1.2),
    DELTA("delta", 0x8E1B1B, Level.DANGER, Tier.ALERT, 4, "CALL TO ARMS", Pattern.PULSE, 1.5),
    GAMMA("gamma", 0xB36BFF, Level.DANGER, Tier.ALERT, 5, "EVACUATION ORDER", Pattern.ROTATE, 1.0),
    EPSILON("epsilon", 0x141414, Level.CRITICAL, Tier.ALERT, 6, "SITE CONTROL LOST", Pattern.ROTATE_FLASH, 1.0),
    OMEGA("omega", 0x2681A5, Level.CRITICAL, Tier.ALERT, 7, "CENTRAL COMMAND CONTROL", Pattern.ROTATE, 3.0),
    ALPHA("alpha", 0xF2F4F5, Level.CRITICAL, Tier.ALERT, 8, "SELF-DESTRUCT ARMED", Pattern.ROTATE, 1.0);

    public enum Tier { CALM, NOTICE, ALERT }

    public enum Pattern { OFF, ROTATE, ROTATE_FLASH, PULSE, STEADY, FLICKER }

    public static final double FLASH_SECONDS = 0.35;
    public static final int FLASH_RED = 0xFF2020;
    public static final int FLASH_AMBER = 0xFFB000;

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

    public boolean locksAlert() {
        return this == OMEGA || this == ALPHA;
    }

    public boolean onLadder() {
        return true;
    }

    public int rank() {
        return rank;
    }

    public boolean atLeast(AlertCode other) {
        return rank >= other.rank;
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
        return this == EPSILON ? FLASH_RED : rgb;
    }

    public int beaconRgb(double time) {
        if (pattern != Pattern.ROTATE_FLASH) return beaconRgb();
        return (long) Math.floor(time / FLASH_SECONDS) % 2 == 0 ? FLASH_RED : FLASH_AMBER;
    }

    public static AlertCode byId(String id) {
        for (AlertCode code : values()) if (code.id.equals(id)) return code;
        return null;
    }
}
