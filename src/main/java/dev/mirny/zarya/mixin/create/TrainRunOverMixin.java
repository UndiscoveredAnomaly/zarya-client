package dev.mirny.zarya.mixin.create;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import dev.mirny.zarya.common.TrainRiders;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.simibubi.create.content.contraptions.ContraptionCollider", remap = false)
public abstract class TrainRunOverMixin {
    @Inject(method = "handleDamageFromTrain", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$spareRiders(Level level, AbstractContraptionEntity contraption, Vec3 trainMotion, Entity entity,
            Vec3 entityMotion, @Coerce Object playerType, CallbackInfoReturnable<Vec3> cir) {
        if (contraption instanceof CarriageContraptionEntity carriage
                && TrainRiders.of(level.isClientSide()).spared(entity.getUUID(), carriage.trainId, entity.tickCount)) {
            cir.setReturnValue(entityMotion);
        }
    }
}
