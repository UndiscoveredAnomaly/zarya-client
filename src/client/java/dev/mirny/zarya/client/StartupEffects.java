package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.StartupTimeline;
import java.util.ArrayList;
import java.util.List;

public final class StartupEffects {
    private static final double FRESH = 3;

    static final ScreenShake.Spec FIRE = new ScreenShake.Spec(2.4F, 2.5F, 12F, 2F);
    static final Shockwave.Spec IGNITION = new Shockwave.Spec(110F, 4F, 2.2F, 0.8F, 1.2F, 200F, 1F, 1F, new ScreenShake.Spec(6F, 5.5F, 10F, 1.6F));
    static final Shockwave.Spec ARRAY = new Shockwave.Spec(30F, 1.5F, 2.5F, 0.45F, 1.6F, 120F, 0F, 1F, new ScreenShake.Spec(2.2F, 2F, 14F, 2F));
    static final Shockwave.Spec CONTAINED = new Shockwave.Spec(60F, 2.8F, 2F, 0.55F, 1.3F, 140F, 0.6F, 0.8F, new ScreenShake.Spec(3F, 3.5F, 9F, 1.6F));
    static final ScreenShake.Spec PEAK = new ScreenShake.Spec(1.2F, 5F, 6F, 1F);
    static final Shockwave.Spec SETTLE = new Shockwave.Spec(40F, 3F, 1.5F, 0.3F, 1.5F, 100F, 0F, 1F, new ScreenShake.Spec(0.6F, 3F, 5F, 1F));
    static final float FIRE_RANGE = 160F;
    static final float PEAK_RANGE = 120F;
    private static final double SETTLE_BEFORE_END = 2.0;

    private record Event(double at, Runnable fire) {
    }

    private static final List<Event> EVENTS = new ArrayList<>();

    static {
        EVENTS.add(new Event(StartupTimeline.FIRE_AT, () -> Shockwaves.feel(FIRE, FIRE_RANGE)));
        EVENTS.add(new Event(StartupTimeline.IGNITE_AT, () -> wave(IGNITION)));
        EVENTS.add(new Event(StartupTimeline.IGNITE_AT + ReactorConstants.FAIL_WHITE_HOLD, () -> FailureEffects.play(ModSounds.EAR_RINGING.get())));
        EVENTS.add(new Event(StartupTimeline.MRSA_AT, () -> wave(ARRAY)));
        EVENTS.add(new Event(StartupTimeline.CONTAINED_AT, () -> wave(CONTAINED)));
        EVENTS.add(new Event(StartupTimeline.PEAK_AT - 2, () -> Shockwaves.feel(PEAK, PEAK_RANGE)));
        EVENTS.add(new Event(StartupTimeline.LENGTH - SETTLE_BEFORE_END, () -> wave(SETTLE)));
    }

    private static double last = -1;

    private StartupEffects() {
    }

    private static void wave(Shockwave.Spec spec) {
        if (ShockwaveSettings.on(ShockwaveSettings.Trigger.STARTUP)) Shockwaves.trigger(spec);
    }

    public static double flashAlpha() {
        double age = ClientState.startupAge();
        if (age < 0) return 0;
        return ReactorConstants.flashAlpha(age - StartupTimeline.IGNITE_AT + ReactorConstants.FAIL_FLASH_AT);
    }

    public static void tick() {
        double age = ClientState.startupAge();
        if (age >= 0 && last >= 0 && age >= last) {
            for (Event e : EVENTS) {
                if (last < e.at() && age >= e.at() && age - e.at() < FRESH) e.fire().run();
            }
        }
        last = age;
    }

    public static void reset() {
        last = -1;
    }
}
