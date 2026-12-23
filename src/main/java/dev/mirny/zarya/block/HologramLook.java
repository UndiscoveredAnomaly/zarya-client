package dev.mirny.zarya.block;

import net.minecraft.util.StringRepresentable;

public enum HologramLook implements StringRepresentable {
    OFF("off"),
    CAUTION("caution"),
    DANGER("danger");

    public static final int DANGER_SIGNAL = 8;

    private static final HologramLook[] VALUES = values();

    private final String id;

    HologramLook(String id) {
        this.id = id;
    }

    public static HologramLook ofSignal(int signal) {
        if (signal >= DANGER_SIGNAL) return DANGER;
        return signal > 0 ? CAUTION : OFF;
    }

    public static HologramLook ofLevel(int level) {
        return VALUES[Math.clamp(level, 0, VALUES.length - 1)];
    }

    public HologramLook max(HologramLook other) {
        return ordinal() >= other.ordinal() ? this : other;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
