package dev.mirny.zarya.client.auth;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import net.neoforged.fml.loading.FMLPaths;

public final class SavedLogin {
    public record Saved(String username, String token) {
    }

    private static final Gson GSON = new Gson();
    private static final int MAX_FIELD = 256;

    private SavedLogin() {
    }

    public static Path defaultPath() {
        return FMLPaths.GAMEDIR.get().resolve("zarya-saved-login.json");
    }

    public static Saved load() {
        return load(defaultPath());
    }

    public static void save(String username, String token) throws IOException {
        save(defaultPath(), username, token);
    }

    public static void clear() {
        clear(defaultPath());
    }

    static Saved load(Path file) {
        try {
            if (!Files.isRegularFile(file)) return null;
            Saved saved = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Saved.class);
            if (saved == null || blank(saved.username()) || blank(saved.token())) return null;
            if (saved.username().length() > MAX_FIELD || saved.token().length() > MAX_FIELD) return null;
            return saved;
        } catch (IOException | JsonSyntaxException e) {
            return null;
        }
    }

    static void save(Path file, String username, String token) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, GSON.toJson(new Saved(username, token)), StandardCharsets.UTF_8);
        try {
            Files.setPosixFilePermissions(tmp, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException ignored) {

        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    static void clear(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {

        }
    }

    private static boolean blank(String text) {
        return text == null || text.isBlank();
    }
}
