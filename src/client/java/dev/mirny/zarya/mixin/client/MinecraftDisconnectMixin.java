package dev.mirny.zarya.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftDisconnectMixin {

    @Inject(method = "clearDownloadedResourcePacks", at = @At("HEAD"), cancellable = true)
    private void zarya$keepServerPack(CallbackInfo ci) {
        ci.cancel();
    }
}
