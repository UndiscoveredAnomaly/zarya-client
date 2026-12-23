package dev.mirny.zarya.mixin.client.figura;

import dev.mirny.zarya.client.model.SoundCancelRule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Avatar.class, remap = false)
public abstract class AvatarSoundMixin {
    @Shadow
    @Final
    public java.util.UUID owner;

    @Inject(method = "playSoundEvent", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private void zarya$limitCancel(String id, FiguraVec3 pos, float volume, float pitch, boolean loop, String category,
                                   String file, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        ClientLevel level = Minecraft.getInstance().level;
        Player self = level == null ? null : level.getPlayerByUUID(owner);
        if (self == null || pos == null) {
            cir.setReturnValue(false);
            return;
        }
        double other = Double.MAX_VALUE;
        for (Player player : level.players()) {
            if (player != self && !player.isSpectator()) other = Math.min(other, player.distanceToSqr(pos.x, pos.y, pos.z));
        }
        if (!SoundCancelRule.allows(category, id, self.distanceToSqr(pos.x, pos.y, pos.z), other)) cir.setReturnValue(false);
    }
}
