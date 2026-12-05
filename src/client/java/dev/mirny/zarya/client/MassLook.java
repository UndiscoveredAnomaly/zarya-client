package dev.mirny.zarya.client;

import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.Snapshot;

public record MassLook(float sparks, float fire) {
    public static final float FIRE_MAX = 3F;
    private static final float SPARKS_BASE = 0.04F;
    private static final float SPARKS_PER_LEVEL = 0.2F;
    private static final float SPARKS_PER_STRESS = 3F;
    private static final float PURGE_SPARKS = 3F;

    public static final MassLook QUIET = new MassLook(0, 0);

    public static MassLook of(Snapshot s, int rail) {
        if (s.outcome() != Outcome.NONE.ordinal()) return QUIET;
        if (s.purgeAge() >= 0) {
            double over = Math.max(0, Math.min(1, (PurgeTimeline.massPercent(s.purgeAge()) - 100) / (PurgeTimeline.MASS_TARGET - 100)));
            if (over > 0) return new MassLook((float) (0.3 + (PURGE_SPARKS - 0.3) * over), (float) (FIRE_MAX * over));
        }
        if (s.mode() != Mode.RUNNING.ordinal() || !s.massCarrying(rail)) return QUIET;
        float level = (float) (s.massLevel()[rail] / 100);
        float stress = (float) Math.min(1, s.massStress()[rail] / 100);
        float sparks = (SPARKS_BASE + SPARKS_PER_LEVEL * level) * (1 + SPARKS_PER_STRESS * stress);
        return new MassLook(sparks, 0);
    }

    public static MassLook now(int rail) {
        return of(dev.mirny.zarya.ClientState.get(), rail);
    }
}
