package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.client.menu.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetClickMixin {
    @Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true)
    private void zarya$menuClick(SoundManager sounds, CallbackInfo ci) {
        if (!Theme.applies(Minecraft.getInstance().screen)) return;
        sounds.play(SimpleSoundInstance.forUI(ModSounds.MENU_CLICK.get(), 1f, 1f));
        ci.cancel();
    }
}
