package dev.mirny.zarya.client;

final class CyclotronBeamFade {
    static final double FADE_IN = 1.5;
    static final double FADE_OUT = 2.0;
    private static final double MAX_STEP = 1.0;

    private double amount;
    private double last = Double.NaN;
    private CyclotronBeamLook.Beam shown = CyclotronBeamLook.Beam.OFF;

    CyclotronBeamLook.Beam step(CyclotronBeamLook.Beam target, boolean cut, double seconds) {
        double dt = Double.isNaN(last) ? Double.POSITIVE_INFINITY : seconds - last;
        last = seconds;
        if (target.lit()) shown = target;
        if (cut || dt < 0 || dt > MAX_STEP) {
            amount = target.lit() && !cut ? 1 : 0;
        } else if (target.lit()) {
            amount = Math.min(1, amount + dt / FADE_IN);
        } else {
            amount = Math.max(0, amount - dt / FADE_OUT);
        }
        if (amount <= 0) {
            if (!target.lit()) shown = CyclotronBeamLook.Beam.OFF;
            return CyclotronBeamLook.Beam.OFF;
        }
        double eased = amount * amount * (3 - 2 * amount);
        return new CyclotronBeamLook.Beam((float) (shown.level() * eased), shown.rgb());
    }
}
