package dev.mirny.zarya.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ZaryaClientConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.ConfigValue<String> SERVER_ADDRESS;
    private static final ModConfigSpec.ConfigValue<String> LAST_USERNAME;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER_ADDRESS = builder
                .comment("Address the Play button connects to. Leave empty for the built-in address.")
                .define("serverAddress", "");
        LAST_USERNAME = builder
                .comment("The username last logged in on the main menu. Filled in for you; never a password.")
                .define("lastUsername", "");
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

    private ZaryaClientConfig() {
    }
}
