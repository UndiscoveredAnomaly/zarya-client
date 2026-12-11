package dev.mirny.zarya.client.model;

import dev.mirny.zarya.client.ZaryaClientConfig;
import dev.mirny.zarya.common.DetailLevel;

public final class DetailSettings {
    private static final String CPM_PROFILE_KEY = "safetyProfile";

    private DetailSettings() {
    }

    private static boolean defaultsChecked;

    public static void applyDefaults() {
        if (defaultsChecked) return;
        defaultsChecked = true;
        if (!ZaryaClientConfig.cpmDetailDefaulted() && setCpm(DetailLevel.FULL)) ZaryaClientConfig.markCpmDetailDefaulted();
        if (FiguraSupport.present() && !ZaryaClientConfig.figuraDetailDefaulted()) {
            FiguraBridge.setPermissionLevel(DetailLevel.FULL.figuraLevel());
            ZaryaClientConfig.markFiguraDetailDefaulted();
        }
    }

    public static boolean set(DetailLevel level) {
        if (!setCpm(level)) return false;
        if (FiguraSupport.present()) FiguraBridge.setPermissionLevel(level.figuraLevel());
        return true;
    }

    private static boolean setCpm(DetailLevel level) {
        try {
            Object config = cpmConfig();
            config.getClass().getMethod("setString", String.class, String.class).invoke(config, CPM_PROFILE_KEY, level.cpmProfile());
            config.getClass().getMethod("save").invoke(config);
            Object access = Class.forName("com.tom.cpm.shared.MinecraftClientAccess").getMethod("get").invoke(null);
            Object loader = access.getClass().getMethod("getDefinitionLoader").invoke(access);
            loader.getClass().getMethod("clearCache").invoke(loader);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
        return true;
    }

    public static String describe() {
        String profile;
        try {
            Object config = cpmConfig();
            profile = (String) config.getClass().getMethod("getString", String.class, String.class).invoke(config, CPM_PROFILE_KEY, "medium");
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "unknown";
        }
        if (!FiguraSupport.present()) {
            DetailLevel level = DetailLevel.ofCpm(profile);
            return level == null ? "custom" : level.label();
        }
        DetailLevel level = DetailLevel.of(profile, FiguraBridge.permissionLevel());
        return level == null ? "custom" : level.label();
    }

    private static Object cpmConfig() throws ReflectiveOperationException {
        return Class.forName("com.tom.cpm.shared.config.ModConfig").getMethod("getCommonConfig").invoke(null);
    }
}
