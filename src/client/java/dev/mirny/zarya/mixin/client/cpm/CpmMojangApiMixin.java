package dev.mirny.zarya.mixin.client.cpm;

import java.io.IOException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.tom.cpm.shared.util.MojangAPI", remap = false)
public abstract class CpmMojangApiMixin {
    @Inject(method = {"joinServer", "uploadSkin"}, at = @At("HEAD"), remap = false)
    private void zarya$noMojang(CallbackInfo ci) throws IOException {
        throw new IOException("Mojang services are turned off in this game.");
    }
}
