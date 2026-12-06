package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.client.menu.ZaryaLoadingOverlay;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class MinecraftLoadingOverlayMixin {
    @Redirect(method = "reloadResourcePacks(ZLnet/minecraft/client/Minecraft$GameLoadCookie;)Ljava/util/concurrent/CompletableFuture;",
            at = @At(value = "NEW", target = "net/minecraft/client/gui/screens/LoadingOverlay"))
    private LoadingOverlay zarya$overlay(Minecraft mc, ReloadInstance reload, Consumer<Optional<Throwable>> onFinish, boolean fadeIn) {
        return new ZaryaLoadingOverlay(mc, reload, onFinish, fadeIn);
    }
}
