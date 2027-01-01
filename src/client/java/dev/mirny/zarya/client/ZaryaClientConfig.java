package dev.mirny.zarya.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ZaryaClientConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.ConfigValue<String> SERVER_ADDRESS;
    private static final ModConfigSpec.ConfigValue<String> LAST_USERNAME;
    private static final ModConfigSpec.BooleanValue FIGURA_DETAIL_DEFAULTED;

    private static final ModConfigSpec.BooleanValue HIDE_VOMIT;
    private static final ModConfigSpec.BooleanValue PANEL_TOOLTIPS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER_ADDRESS = builder
                .comment("Address the Play button connects to. Leave empty for the built-in address.")
                .define("serverAddress", "");
        LAST_USERNAME = builder
                .comment("The username last logged in on the main menu. Filled in for you; never a password.")
                .define("lastUsername", "");
        FIGURA_DETAIL_DEFAULTED = builder
                .comment("Set by the game once it has put the Figura detail setting to full. Change the detail with /model detail.")
                .define("figuraDetailDefaulted", false);
        HIDE_VOMIT = builder
                .comment("Hide vomit on the floor and its sound. Also a button in Options.")
                .define("hideVomit", false);
        PANEL_TOOLTIPS = builder
                .comment("Say what a control on a reactor panel does while you look at it. Also a button in Options.")
                .define("panelTooltips", true);
        SPEC = builder.build();
    }

    public static String serverAddress() {
        return SERVER_ADDRESS.get().trim();
    }

    public static String lastUsername() {
        return LAST_USERNAME.get().trim();
    }

    public static void setLastUsername(String value) {
        LAST_USERNAME.set(value);
        LAST_USERNAME.save();
    }

    public static boolean figuraDetailDefaulted() {
        return FIGURA_DETAIL_DEFAULTED.get();
    }

    public static void markFiguraDetailDefaulted() {
        FIGURA_DETAIL_DEFAULTED.set(true);
        FIGURA_DETAIL_DEFAULTED.save();
    }

    public static boolean hideVomit() {
        return SPEC.isLoaded() && HIDE_VOMIT.get();
    }

    public static void setHideVomit(boolean value) {
        HIDE_VOMIT.set(value);
        HIDE_VOMIT.save();
    }

    public static boolean panelTooltips() {
        return !SPEC.isLoaded() || PANEL_TOOLTIPS.get();
    }

    public static void setPanelTooltips(boolean value) {
        PANEL_TOOLTIPS.set(value);
        PANEL_TOOLTIPS.save();
    }

    private ZaryaClientConfig() {
    }
}
