package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.BentParts;
import dev.mirny.zarya.client.LimpClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelLimpMixin {
    @Unique
    private BentParts zarya$bent;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void zarya$putBack(LivingEntity body, float swing, float amount, float age, float yaw, float pitch, CallbackInfo ci) {
        if (zarya$bent == null) return;
        zarya$bent.putBack();
        zarya$bent = null;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void zarya$limp(LivingEntity body, float swing, float amount, float age, float yaw, float pitch, CallbackInfo ci) {
        if (!LimpClient.bends(body)) return;
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        zarya$bent = new BentParts(model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg);
        LimpClient.pose(model, body);
    }
}
