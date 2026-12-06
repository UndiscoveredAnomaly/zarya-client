package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.menu.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonMixin {
    @Shadow
    protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void zarya$themed(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!Theme.applies(Minecraft.getInstance().screen)) return;
        Theme.drawSlider(g, (AbstractWidget) (Object) this, value);
        ci.cancel();
    }
}
