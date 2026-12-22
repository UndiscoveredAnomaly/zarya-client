package dev.mirny.zarya.common;

public final class MojangCutoff {
    public static final String DEAD_HOST = "https://mojang-disabled.invalid";

    private MojangCutoff() {
    }

    public static void apply() {
        System.setProperty("minecraft.api.session.host", DEAD_HOST);
        System.setProperty("minecraft.api.services.host", DEAD_HOST);
        System.clearProperty("minecraft.api.env");
    }
}
