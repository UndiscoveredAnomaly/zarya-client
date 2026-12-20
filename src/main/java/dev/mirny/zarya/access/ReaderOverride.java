package dev.mirny.zarya.access;

import java.util.Locale;

public enum ReaderOverride {
    NONE(0),
    OPEN(0xFF2EE84A),
    LOCKED(0xFFF0281E),
    EMERGENCY(0xFFF5C21A);

    public static final int FLASH_TICKS = 10;

    private final int argb;

    ReaderOverride(int argb) {
        this.argb = argb;
    }

    public int argb() {
        return argb;
    }

    public boolean lit(long gameTime) {
        if (this == NONE) return false;
        if (this != EMERGENCY) return true;
        return Math.floorMod(gameTime, 2L * FLASH_TICKS) < FLASH_TICKS;
    }

    public ReaderOverride toggled(ReaderOverride wanted) {
        return this == wanted ? NONE : wanted;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ReaderOverride byKey(String key) {
        for (ReaderOverride o : values()) if (o.key().equals(key)) return o;
        return NONE;
    }
}
