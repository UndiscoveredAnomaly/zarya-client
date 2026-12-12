package dev.mirny.zarya.client.auth;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.auth.ClientHash;
import java.io.IOException;
import java.nio.file.Path;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

final class ClientIntegrity {
    private static String cached;

    private ClientIntegrity() {
    }

    static synchronized String hash() {
        if (cached == null) cached = compute();
        return cached;
    }

    static String version() {
        try {
            return ZaryaMod.version();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static String compute() {
        String dev = System.getProperty("zarya.dev.clientHash");
        if (dev != null && !FMLLoader.isProduction()) return dev;
        try {
            Path jar = ModList.get().getModFileById(ZaryaMod.ID).getFile().getFilePath();
            return ClientHash.of(jar);
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }
}
