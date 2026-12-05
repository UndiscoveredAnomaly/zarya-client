package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ScreenShakes {
    private static final ScreenShake ENGINE = new ScreenShake();
    private static final float[] TURN = new float[3];

    private ScreenShakes() {
    }

    public static void shake(ScreenShake.Spec spec, double scale) {
        ENGINE.add(spec, scale, now());
    }

    public static void reset() {
        ENGINE.clear();
    }

    private static double now() {
        return System.nanoTime() / 1e9;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (ENGINE.count() == 0) return;
        ENGINE.sample(now(), TURN);
        event.setPitch(event.getPitch() + TURN[0]);
        event.setYaw(event.getYaw() + TURN[1]);
        event.setRoll(event.getRoll() + TURN[2]);
    }
}
