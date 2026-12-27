package dev.mirny.zarya.mixin.client.cpm;

import dev.mirny.zarya.common.ModelLimits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.tom.cpm.shared.editor.Exporter$ModelWriter", remap = false)
public abstract class CpmExportSizeMixin {
    private static final int ZARYA$CPM_LIMIT = 30720;

    @Shadow
    private byte[] buffer;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 1)
    private void zarya$bigModelsFit(CallbackInfo ci) {
        if (buffer.length == ZARYA$CPM_LIMIT) buffer = new byte[ModelLimits.MAX_CPM_DATA_BLOCK];
    }
}
