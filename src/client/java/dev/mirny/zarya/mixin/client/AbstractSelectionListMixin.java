package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.menu.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin {
    @Inject(method = "renderListBackground", at = @At("HEAD"), cancellable = true)
    private void zarya$noListBackground(GuiGraphics g, CallbackInfo ci) {
        if (Theme.applies(Minecraft.getInstance().screen)) ci.cancel();
    }

    @Inject(method = "renderListSeparators", at = @At("HEAD"), cancellable = true)
    private void zarya$noListSeparators(GuiGraphics g, CallbackInfo ci) {
        if (Theme.applies(Minecraft.getInstance().screen)) ci.cancel();
    }
}
