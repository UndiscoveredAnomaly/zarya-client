package dev.mirny.zarya.access;

import java.util.Locale;

public enum IdTier {
    NORMAL(4), SILVER(6), GOLD(-1), CENTCOM(-1);

    private final int extrasCap;

    IdTier(int extrasCap) {
        this.extrasCap = extrasCap;
    }

    public int extrasCap() {
        return extrasCap;
    }

    public boolean unlimited() {
        return extrasCap < 0;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static IdTier ofTrim(String trimKey) {
        return IdJob.byKey(trimKey).map(IdJob::tier)
                .orElseGet(() -> CentcomJob.byKey(trimKey).map(j -> CENTCOM).orElse(NORMAL));
    }

    public static IdTier byKey(String key) {
        for (IdTier tier : values()) if (tier.key().equals(key)) return tier;
        return NORMAL;
    }
}
