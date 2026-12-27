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
        if (!cpmChosen()) setCpm(DetailLevel.FULL);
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

    private static boolean cpmChosen() {
        try {
            Object settings = cpmSettings();
            return (boolean) settings.getClass().getMethod("hasEntry", String.class).invoke(settings, CPM_PROFILE_KEY);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    private static boolean setCpm(DetailLevel level) {
        try {
            Object config = cpmConfig();
            Object settings = cpmSettings();
            settings.getClass().getMethod("setString", String.class, String.class).invoke(settings, CPM_PROFILE_KEY, level.cpmProfile());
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
            Object settings = cpmSettings();
            profile = (String) settings.getClass().getMethod("getString", String.class, String.class).invoke(settings, CPM_PROFILE_KEY, "medium");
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

    private static Object cpmSettings() throws ReflectiveOperationException {
        Object config = cpmConfig();
        return config.getClass().getMethod("getEntry", String.class).invoke(config, "globalSettings");
    }

    private static Object cpmConfig() throws ReflectiveOperationException {
        return Class.forName("com.tom.cpm.shared.config.ModConfig").getMethod("getCommonConfig").invoke(null);
    }
}
