package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.client.ZaryaClientConfig;
import net.neoforged.fml.loading.FMLLoader;

final class MenuServer {
    static final String PRODUCTION = "135.148.49.187:27757";
    static final String LOCAL = "127.0.0.1:25565";

    private MenuServer() {
    }

    static String address() {
        return choose(ZaryaClientConfig.serverAddress(), FMLLoader.isProduction());
    }

    static String choose(String override, boolean production) {
        if (override != null && !override.isBlank()) return override.trim();
        return production ? PRODUCTION : LOCAL;
    }
}
