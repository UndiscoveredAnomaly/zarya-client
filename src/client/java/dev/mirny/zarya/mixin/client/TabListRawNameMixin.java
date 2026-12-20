package dev.mirny.zarya.mixin.client;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerTabOverlay.class, priority = 5000)
public abstract class TabListRawNameMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void zarya$rawName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        Component tagged = info.getTabListDisplayName();
        cir.setReturnValue(tagged != null ? tagged : Component.literal(info.getProfile().getName()));
    }
}
