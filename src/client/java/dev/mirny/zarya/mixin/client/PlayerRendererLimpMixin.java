package dev.mirny.zarya.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.client.LimpClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererLimpMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("HEAD"), cancellable = true)
    private void zarya$limp(AbstractClientPlayer body, PoseStack stack, float bob, float yaw, float partial, float scale, CallbackInfo ci) {
        if (LimpClient.turnBody(body, stack, yaw, partial)) ci.cancel();
    }
}
