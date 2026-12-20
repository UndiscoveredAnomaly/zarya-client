package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.BuildRights;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class BuildRightsMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = {"startDestroyBlock", "continueDestroyBlock"}, at = @At("HEAD"), cancellable = true)
    private void zarya$noBreaking(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (!BuildRights.allowed()) cir.setReturnValue(false);
    }

    @Inject(method = "adjustPlayer", at = @At("TAIL"))
    private void zarya$adjust(Player player, CallbackInfo ci) {
        BuildRights.apply(player);
    }

    @Inject(method = {"setLocalMode(Lnet/minecraft/world/level/GameType;Lnet/minecraft/world/level/GameType;)V",
            "setLocalMode(Lnet/minecraft/world/level/GameType;)V"}, at = @At("TAIL"))
    private void zarya$mode(CallbackInfo ci) {
        BuildRights.apply(minecraft.player);
    }
}
