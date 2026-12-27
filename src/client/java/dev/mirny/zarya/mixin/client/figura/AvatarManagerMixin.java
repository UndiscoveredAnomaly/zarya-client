package dev.mirny.zarya.mixin.client.figura;

import dev.mirny.zarya.client.model.FiguraBridge;
import java.util.Set;
import java.util.UUID;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AvatarManager.class, remap = false)
public abstract class AvatarManagerMixin {
    @Shadow
    @Final
    private static Set<UUID> FETCHED_USERS;

    @Inject(method = "fetchBackend", at = @At("HEAD"), remap = false, require = 1)
    private static void zarya$bringBack(UUID id, CallbackInfo ci) {
        if (!FETCHED_USERS.contains(id)) FiguraBridge.missing(id);
    }
}
