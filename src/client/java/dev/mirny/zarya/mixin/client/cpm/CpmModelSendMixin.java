package dev.mirny.zarya.mixin.client.cpm;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.tom.cpm.shared.network.NetworkUtil", remap = false)
public abstract class CpmModelSendMixin {
    @Inject(method = "sendSkinDataToServer", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private static void zarya$noCpmUpload(CallbackInfo ci) {
        ci.cancel();
    }
}
