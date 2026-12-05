package dev.mirny.zarya.mixin;

import dev.mirny.zarya.client.ZaryaMusicOptions;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundOptionsScreen.class)
public abstract class SoundOptionsScreenMixin {
    @Inject(
            method = "addOptions",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER))
    private void zarya$addMusicSlider(CallbackInfo ci) {
        OptionsList list = ((OptionsSubScreenAccessor) this).zarya$list();
        if (list != null) list.addBig(ZaryaMusicOptions.slider());
    }
}
