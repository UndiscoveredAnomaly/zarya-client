package dev.mirny.zarya.mixin.client.cpm;

import dev.mirny.zarya.client.model.CpmBridge;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.tom.cpm.shared.editor.Exporter", remap = false)
public abstract class CpmExportOverflowMixin {
    @Inject(method = "handleOverflow", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private static void zarya$tooBig(byte[] data, Consumer<?> link, String reason, @Coerce Object gui, @Coerce Object editor, CallbackInfo ci) {
        CpmBridge.exportTooBig(gui, reason, data.length);
        ci.cancel();
    }
}
