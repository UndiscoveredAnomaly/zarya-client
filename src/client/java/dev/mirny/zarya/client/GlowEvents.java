package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class GlowEvents {
    private GlowEvents() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            ViewCull.frame(event.getFrustum());
            ScreenCache.sweep();
            Glow.beginFrame();
            Lens.beginFrame();
            BeaconLights.beginFrame();
            CoreLights.beginFrame();
            CoreVolume.beginFrame();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            BeaconLights.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            CoreLights.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            CoreVolume.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Glow.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Lens.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Glow.runLate(event.getModelViewMatrix(), event.getProjectionMatrix());
            ChamberProbe.run();
        }
    }
}
