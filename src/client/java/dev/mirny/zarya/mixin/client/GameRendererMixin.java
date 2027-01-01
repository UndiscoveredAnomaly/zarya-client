package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.ScreenEffects;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void zarya$screenEffects(DeltaTracker delta, CallbackInfo info) {
        ScreenEffects.render();
    }
}
