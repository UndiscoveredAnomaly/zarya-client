package dev.mirny.zarya.mixin.client.create;

import dev.mirny.zarya.client.BuildRights;
import dev.mirny.zarya.common.CreateContraptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.simibubi.create.content.contraptions.AbstractContraptionEntity", remap = false)
public abstract class TrainControlsClickMixin {
    @Inject(method = "handlePlayerInteraction", at = @At("HEAD"), cancellable = true, remap = false)
    private void zarya$noDriving(Player player, BlockPos localPos, Direction side, InteractionHand hand, CallbackInfoReturnable<Boolean> cir) {
        if (!player.level().isClientSide() || BuildRights.allowed()) return;
        try {
            if (CreateContraptions.isBlock(this, localPos, CreateContraptions.CONTROLS_BEHAVIOUR)) cir.setReturnValue(false);
        } catch (ReflectiveOperationException | RuntimeException e) {
            cir.setReturnValue(false);
        }
    }
}
