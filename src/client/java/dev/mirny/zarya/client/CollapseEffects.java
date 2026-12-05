package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.ArrayList;
import java.util.List;

public final class CollapseEffects {
    private static final double FRESH = 3;

    static final Shockwave.Spec COLLAPSE = new Shockwave.Spec(140F, 5F, 2.2F, 0.8F, 1.2F, 220F, 1F, 0.9F, new ScreenShake.Spec(8F, 7F, 9F, 1.6F));
    static final ScreenShake.Spec[] BUILD = {
            new ScreenShake.Spec(0.6F, 6F, 6F, 1F), new ScreenShake.Spec(0.9F, 8F, 7F, 1F), new ScreenShake.Spec(1.4F, 8F, 8F, 1F),
            new ScreenShake.Spec(2.2F, 7F, 9F, 1F), new ScreenShake.Spec(3.2F, 4F, 11F, 1F)};
    private static final double[] BUILD_AT = {44, 52, 60, 66, 70};
    static final ScreenShake.Spec STANDING = new ScreenShake.Spec(1F, 14F, 5F, 1F);
    private static final double[] STANDING_AT = {80, 95, 110, 125, 140, 155};
    static final float RANGE = 160F;

    private record Event(double at, Runnable fire) {
    }

    private static final List<Event> EVENTS = new ArrayList<>();

    static {
        for (int i = 0; i < BUILD.length; i++) {
            ScreenShake.Spec spec = BUILD[i];
            EVENTS.add(new Event(BUILD_AT[i], () -> Shockwaves.feel(spec, RANGE)));
        }
        EVENTS.add(new Event(CoreCollapse.AT, CollapseEffects::collapse));
        EVENTS.add(new Event(CoreCollapse.AT + ReactorConstants.FAIL_WHITE_HOLD, () -> FailureEffects.play(ModSounds.EAR_RINGING.get())));
        for (double at : STANDING_AT) EVENTS.add(new Event(at, () -> Shockwaves.feel(STANDING, RANGE)));
    }

    private static double last = Double.NEGATIVE_INFINITY;

    private CollapseEffects() {
    }

    private static void collapse() {
        if (ShockwaveSettings.on(ShockwaveSettings.Trigger.COLLAPSE)) Shockwaves.trigger(COLLAPSE);
        else Shockwaves.feel(COLLAPSE.shake(), COLLAPSE.range());
    }

    public static double flashAlpha() {
        double t = ClientState.p4Clock();
        if (!(t >= CoreCollapse.AT)) return 0;
        return ReactorConstants.flashAlpha(t - CoreCollapse.AT + ReactorConstants.FAIL_FLASH_AT);
    }

    public static void tick() {
        double t = ClientState.p4Clock();
        if (!Double.isInfinite(t) && t >= last) {
            for (Event e : EVENTS) {
                if (last < e.at() && t >= e.at() && t - e.at() < FRESH) e.fire().run();
            }
        }
        last = t;
    }

    public static void reset() {
        last = Double.NEGATIVE_INFINITY;
    }
}
