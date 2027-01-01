package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.Dyslexia;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class TooltipReadingMixin {
    @Inject(method = "renderTooltipInternal", at = @At("HEAD"))
    private void zarya$tooltipStarts(CallbackInfo ci) {
        Dyslexia.enter();
    }

    @Inject(method = "renderTooltipInternal", at = @At("RETURN"))
    private void zarya$tooltipEnds(CallbackInfo ci) {
        Dyslexia.leave();
    }
}
