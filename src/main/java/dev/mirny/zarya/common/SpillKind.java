package dev.mirny.zarya.common;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

public enum SpillKind implements StringRepresentable {
    DROPS, SPRAY, SPLATTER, POOL, TRAIL, TRACKS, VOMIT;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean wet() {
        return this == SPLATTER || this == POOL;
    }

    public static SpillKind dripped(SpillKind now, boolean lying) {
        if (now == null || now == TRACKS) return DROPS;
        return switch (now) {
            case DROPS, TRAIL -> SPRAY;
            case SPRAY -> SPLATTER;
            case SPLATTER -> lying ? POOL : SPLATTER;
            default -> now;
        };
    }

    public static SpillKind splattered(SpillKind now) {
        return now == POOL ? POOL : SPLATTER;
    }

    public static SpillKind smeared(SpillKind now) {
        return now == null || now == DROPS || now == TRACKS ? TRAIL : now;
    }

    public static SpillKind tracked(SpillKind now) {
        return now == null ? TRACKS : now;
    }
}
