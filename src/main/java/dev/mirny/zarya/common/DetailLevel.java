package dev.mirny.zarya.common;

import java.util.Locale;

public enum DetailLevel {
    OFF("high", 0),
    LOW("medium", 2),
    MEDIUM("low", 3),
    FULL("off", 4);

    private final String cpmProfile;
    private final int figuraLevel;

    DetailLevel(String cpmProfile, int figuraLevel) {
        this.cpmProfile = cpmProfile;
        this.figuraLevel = figuraLevel;
    }

    public String cpmProfile() {
        return cpmProfile;
    }

    public int figuraLevel() {
        return figuraLevel;
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static DetailLevel parse(String text) {
        for (DetailLevel level : values()) {
            if (level.label().equals(text.toLowerCase(Locale.ROOT))) return level;
        }
        return null;
    }

    public static DetailLevel of(String cpmProfile, int figuraLevel) {
        for (DetailLevel level : values()) {
            if (level.cpmProfile.equals(cpmProfile) && level.figuraLevel == figuraLevel) return level;
        }
        return null;
    }

    public static DetailLevel ofCpm(String cpmProfile) {
        for (DetailLevel level : values()) {
            if (level.cpmProfile.equals(cpmProfile)) return level;
        }
        return null;
    }
}
