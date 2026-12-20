package dev.mirny.zarya.mixin.client.effortless;

import dev.mirny.zarya.client.BuildRights;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "neoforge.nl.requios.effortlessbuilding.NeoForgeClientSetup$GameEvents", remap = false)
public abstract class EffortlessEventsMixin {
    @Inject(method = "onClientTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$noKeys(ClientTickEvent.Post event, CallbackInfo ci) {
        if (!BuildRights.allowed()) ci.cancel();
    }

    @Inject(method = "onRenderGui", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$noGui(RenderGuiEvent.Post event, CallbackInfo ci) {
        if (!BuildRights.allowed()) ci.cancel();
    }

    @Inject(method = "onRenderLevel", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$noPreview(RenderLevelStageEvent event, CallbackInfo ci) {
        if (!BuildRights.allowed()) ci.cancel();
    }

    @Inject(method = "onLeftClickBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private static void zarya$noLeftClick(PlayerInteractEvent.LeftClickBlock event, CallbackInfo ci) {
        if (!BuildRights.allowed()) ci.cancel();
    }
}
