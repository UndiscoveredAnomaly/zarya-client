package dev.mirny.zarya.mixin.client.cpm;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.tom.cpm.shared.network.packet.SetSkinS2C", remap = false)
public abstract class CpmModelPacketMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void zarya$modelsComeFromOurServer(CallbackInfo ci) {
        ci.cancel();
    }
}
