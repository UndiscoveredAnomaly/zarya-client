package dev.mirny.zarya.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ZaryaClientConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.ConfigValue<String> SERVER_ADDRESS;
    private static final ModConfigSpec.ConfigValue<String> LAST_USERNAME;
    private static final ModConfigSpec.BooleanValue CPM_DETAIL_DEFAULTED;
    private static final ModConfigSpec.BooleanValue FIGURA_DETAIL_DEFAULTED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER_ADDRESS = builder
                .comment("Address the Play button connects to. Leave empty for the built-in address.")
                .define("serverAddress", "");
        LAST_USERNAME = builder
                .comment("The username last logged in on the main menu. Filled in for you; never a password.")
                .define("lastUsername", "");
        CPM_DETAIL_DEFAULTED = builder
                .comment("Set by the game once it has put the CPM detail setting to full. Change the detail with /model detail.")
                .define("cpmDetailDefaulted", false);
        FIGURA_DETAIL_DEFAULTED = builder
                .comment("Set by the game once it has put the Figura detail setting to full. Change the detail with /model detail.")
                .define("figuraDetailDefaulted", false);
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

    public static boolean cpmDetailDefaulted() {
        return CPM_DETAIL_DEFAULTED.get();
    }

    public static void markCpmDetailDefaulted() {
        CPM_DETAIL_DEFAULTED.set(true);
        CPM_DETAIL_DEFAULTED.save();
    }

    public static boolean figuraDetailDefaulted() {
        return FIGURA_DETAIL_DEFAULTED.get();
    }

    public static void markFiguraDetailDefaulted() {
        FIGURA_DETAIL_DEFAULTED.set(true);
        FIGURA_DETAIL_DEFAULTED.save();
    }

    private ZaryaClientConfig() {
    }
}
