package dev.mirny.zarya.client.model;

import dev.mirny.zarya.ZaryaMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class AvatarSoundReload {
    private AvatarSoundReload() {
    }

    @SubscribeEvent
    public static void onEngine(SoundEngineLoadEvent event) {
        if (FiguraSupport.present()) FiguraBridge.reloadSounds();
    }
}
