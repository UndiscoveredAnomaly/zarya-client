package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.BentParts;
import dev.mirny.zarya.client.LimpClient;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerModel.class)
public abstract class VillagerModelLimpMixin {
    @Shadow
    @Final
    private ModelPart head;
    @Shadow
    @Final
    private ModelPart rightLeg;
    @Shadow
    @Final
    private ModelPart leftLeg;

    @Unique
    private BentParts zarya$bent;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", at = @At("HEAD"))
    private void zarya$putBack(Entity body, float swing, float amount, float age, float yaw, float pitch, CallbackInfo ci) {
        if (zarya$bent == null) return;
        zarya$bent.putBack();
        zarya$bent = null;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", at = @At("TAIL"))
    private void zarya$limp(Entity body, float swing, float amount, float age, float yaw, float pitch, CallbackInfo ci) {
        if (!(body instanceof LivingEntity living) || !LimpClient.bends(living)) return;
        zarya$bent = new BentParts(head, rightLeg, leftLeg);
        LimpClient.pose(head, rightLeg, leftLeg, living);
    }
}
