package dev.mirny.zarya.client;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;

public final class CollapseCreakLook {
    public static final double LEAD = 10;
    public static final double START = ReactorConstants.P4_COLLAPSE_AT - LEAD;

    private CollapseCreakLook() {
    }

    public static boolean active(Snapshot s, double p4Clock) {
        return s.meltdown() == Meltdown.P4.ordinal() && s.outcome() == Outcome.NONE.ordinal() && p4Clock >= START;
    }
}
