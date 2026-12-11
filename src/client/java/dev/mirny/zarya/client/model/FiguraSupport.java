package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.FiguraMixinPlugin;
import net.neoforged.fml.ModList;

public final class FiguraSupport {
    private FiguraSupport() {
    }

    public static boolean present() {
        return ModList.get() != null && ModList.get().getModContainerById("figura")
                .map(c -> c.getModInfo().getVersion().toString().equals(FiguraMixinPlugin.SUPPORTED_VERSION)).orElse(false);
    }

    public static boolean installed() {
        return ModList.get() != null && ModList.get().isLoaded("figura");
    }
}
