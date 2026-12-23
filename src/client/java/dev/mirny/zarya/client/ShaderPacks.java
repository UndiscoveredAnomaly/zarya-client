package dev.mirny.zarya.client;

import java.lang.reflect.Method;
import net.neoforged.fml.ModList;

final class ShaderPacks {
    private static boolean resolved;
    private static Object api;
    private static Method inUse;
    private static Method shadow;

    private ShaderPacks() {
    }

    static boolean inUse() {
        return ask(true);
    }

    static boolean shadowPass() {
        return ask(false);
    }

    private static boolean ask(boolean pack) {
        if (!resolved) {
            resolved = true;
            if (ModList.get().isLoaded("iris")) {
                try {
                    Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    api = type.getMethod("getInstance").invoke(null);
                    inUse = type.getMethod("isShaderPackInUse");
                    shadow = type.getMethod("isRenderingShadowPass");
                } catch (ReflectiveOperationException | LinkageError e) {
                    api = null;
                    inUse = null;
                }
            }
        }
        if (inUse == null) return false;
        try {
            return (Boolean) (pack ? inUse : shadow).invoke(api);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }
}
