package dev.mirny.zarya.client;

import java.lang.reflect.Method;
import net.neoforged.fml.ModList;

final class ShaderPacks {
    private static boolean resolved;
    private static Object api;
    private static Method inUse;

    private ShaderPacks() {
    }

    static boolean inUse() {
        if (!resolved) {
            resolved = true;
            if (ModList.get().isLoaded("iris")) {
                try {
                    Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    api = type.getMethod("getInstance").invoke(null);
                    inUse = type.getMethod("isShaderPackInUse");
                } catch (ReflectiveOperationException | LinkageError e) {
                    api = null;
                    inUse = null;
                }
            }
        }
        if (inUse == null) return false;
        try {
            return (Boolean) inUse.invoke(api);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }
}
