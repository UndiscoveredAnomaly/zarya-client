package dev.mirny.zarya.mixin.client.figura;

import com.mojang.datafixers.util.Pair;
import dev.mirny.zarya.client.model.FiguraBridge;
import java.util.List;
import java.util.UUID;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.UserData;
import org.figuramc.figura.backend2.NetworkStuff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NetworkStuff.class, remap = false)
public abstract class NetworkStuffMixin {
    @Inject(method = "getUser", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$getUser(UserData user, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "getAvatar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$getAvatar(UserData target, UUID owner, String id, String hash, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "uploadAvatar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$upload(Avatar avatar, CallbackInfo ci) {
        FiguraBridge.uploadAvatar(avatar);
        ci.cancel();
    }

    @Inject(method = "deleteAvatar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$delete(String avatar, CallbackInfo ci) {
        FiguraBridge.deleteAvatar();
        ci.cancel();
    }

    @Inject(method = "equipAvatar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$equip(List<Pair<UUID, String>> avatars, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "setBadge", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$setBadge(int badge, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "clearBadge", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$clearBadge(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "fetchMOTD", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$noMotd(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "sendPing", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$ping(int id, boolean sync, byte[] data, CallbackInfo ci) {
        FiguraBridge.sendPing(id, data);
        ci.cancel();
    }
}
