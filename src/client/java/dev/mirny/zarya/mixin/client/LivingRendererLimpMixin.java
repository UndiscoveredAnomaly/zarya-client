package dev.mirny.zarya.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.client.LimpClient;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingRendererLimpMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("HEAD"), cancellable = true)
    private void zarya$limp(LivingEntity body, PoseStack stack, float bob, float yaw, float partial, float scale, CallbackInfo ci) {
        if (LimpClient.turnBody(body, stack, yaw, partial)) ci.cancel();
    }
}
