package dev.mirny.zarya.mixin.create;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import dev.mirny.zarya.common.TrainRiders;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.simibubi.create.content.contraptions.AbstractContraptionEntity", remap = false)
public abstract class TrainRiderMixin {
    @Inject(method = "registerColliding", at = @At("HEAD"), remap = false)
    private void zarya$standing(Entity rider, CallbackInfo ci) {
        if ((Object) this instanceof CarriageContraptionEntity carriage && carriage.trainId != null) {
            TrainRiders.of(carriage.level().isClientSide()).standing(rider.getUUID(), carriage.trainId, rider.tickCount);
        }
    }

    @Inject(method = "removePassenger", at = @At("HEAD"), remap = false)
    private void zarya$leftSeat(Entity rider, CallbackInfo ci) {
        if ((Object) this instanceof CarriageContraptionEntity carriage && carriage.trainId != null) {
            TrainRiders.of(carriage.level().isClientSide()).leftSeat(rider.getUUID(), carriage.trainId, rider.tickCount);
        }
    }
}
