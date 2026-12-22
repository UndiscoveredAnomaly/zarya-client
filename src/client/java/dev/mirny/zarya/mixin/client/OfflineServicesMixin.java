package dev.mirny.zarya.mixin.client;

import com.mojang.authlib.minecraft.UserApiService;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class OfflineServicesMixin {
    @Inject(method = "createUserApiService", at = @At("HEAD"), cancellable = true)
    private void zarya$offlineUserApi(CallbackInfoReturnable<UserApiService> cir) {
        cir.setReturnValue(UserApiService.OFFLINE);
    }

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
                    ordinal = 0))
    private CompletableFuture<Object> zarya$noProfileLookup(Supplier<Object> lookup, Executor executor) {
        return CompletableFuture.completedFuture(null);
    }
}
