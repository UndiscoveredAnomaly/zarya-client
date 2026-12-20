package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.ModelEntry;
import dev.mirny.zarya.common.ModelHash;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;
import dev.mirny.zarya.net.ModelPingSendPayload;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.neoforged.neoforge.network.PacketDistributor;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.CacheAvatarLoader;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.avatar.local.LocalAvatarLoader;
import org.figuramc.figura.config.ConfigManager;
import org.figuramc.figura.config.Configs;

public final class FiguraBridge {
    private static final long COMPILE_TIMEOUT_MS = 30000;
    private static final long REQUEST_RETRY_MS = 8000;
    private static final int REQUEST_TRIES = 4;

    private record Wanted(String hash, long sentAt, int tries, boolean sleeper) {
    }

    private static final Map<UUID, Wanted> WANTED = new HashMap<>();
    private static final Map<UUID, String> SLEEPERS = new HashMap<>();
    private static String lastName;
    private static String pendingName;
    private static long pendingDeadline;
    private static String uploadedHash;

    private FiguraBridge() {
    }

    public static Path avatarDirectory() {
        return LocalAvatarFetcher.getLocalAvatarDirectory();
    }

    public static List<String> names() {
        List<String> names = new ArrayList<>();
        Path root = avatarDirectory();
        try (Stream<Path> children = Files.list(root)) {
            children.filter(Files::isDirectory).map(p -> p.getFileName().toString())
                    .filter(n -> !n.startsWith(".") && !n.startsWith("#")).sorted(String.CASE_INSENSITIVE_ORDER).forEach(names::add);
        } catch (IOException e) {
            return names;
        }
        return names;
    }

    public static String lastName() {
        return lastName;
    }

    public static void use(String name) {
        Path root = avatarDirectory().toAbsolutePath().normalize();
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root) || path.equals(root) || !Files.isDirectory(path)) {
            ModelClient.say("There is no avatar folder called '" + name + "'. Try /model list.");
            return;
        }
        lastName = name;
        pendingName = name;
        pendingDeadline = System.currentTimeMillis() + COMPILE_TIMEOUT_MS;
        AvatarManager.loadLocalAvatar(path);
        ModelClient.say("Loading avatar '" + name + "'...");
    }

    public static void tick() {
        retryRequests();
        if (pendingName == null) return;
        String error = LocalAvatarLoader.getLoadError();
        if (error != null) {
            ModelClient.say("Avatar '" + pendingName + "' failed to load: " + error);
            pendingName = null;
            return;
        }
        Avatar avatar = AvatarManager.getLoadedAvatar(ModelClient.localId());
        if (avatar != null && avatar.nbt != null && avatar.loaded) {
            String name = pendingName;
            pendingName = null;
            if (avatar.scriptError) {
                ModelClient.say("Avatar '" + name + "' has script errors. Fix them and run /model reload.");
                return;
            }
            send(avatar, name);
        } else if (System.currentTimeMillis() > pendingDeadline) {
            ModelClient.say("Avatar '" + pendingName + "' took too long to load.");
            pendingName = null;
        }
    }

    public static void uploadAvatar(Avatar avatar) {
        if (avatar == null || avatar.nbt == null) return;
        send(avatar, lastName != null ? lastName : "avatar");
    }

    private static void send(Avatar avatar, String name) {
        if (!ModelClient.connected()) {
            ModelClient.say("Join the server first.");
            return;
        }
        byte[] data;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.writeCompressed(avatar.nbt, out);
            data = out.toByteArray();
        } catch (IOException e) {
            ModelClient.say("Could not pack avatar '" + name + "'.");
            return;
        }
        if (data.length > ModelLimits.MAX_FIGURA) {
            ModelClient.say("Avatar '" + name + "' is " + (data.length / 1024) + " KB; the limit is " + (ModelLimits.MAX_FIGURA / 1024) + " KB.");
            return;
        }
        LocalAvatarLoader.loadAvatar(null, null);
        AvatarManager.localUploaded = true;
        uploadedHash = ModelHash.sha256(data);
        ModelClient.upload(ModelKind.FIGURA, name, data);
    }

    public static void deleteAvatar() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.connection.sendCommand("model clear");
    }

    public static void sendPing(int id, byte[] data) {
        if (!AvatarManager.localUploaded || !ModelClient.connected() || data.length > ModelLimits.PING_MAX_BYTES) return;
        PacketDistributor.sendToServer(new ModelPingSendPayload(id, data));
    }

    public static void receivePing(UUID owner, int id, byte[] data) {
        Avatar avatar = AvatarManager.getLoadedAvatar(owner);
        if (avatar != null) avatar.runPing(id, data);
    }

    public static void show(ModelEntry entry) {
        UUID id = entry.player();
        if (!ModelLimits.validHash(entry.hash())) return;
        if (id.equals(ModelClient.localId()) && entry.hash().equals(uploadedHash)) return;
        Path cached = CacheAvatarLoader.getAvatarCacheDirectory().resolve(entry.hash() + ".nbt");
        if (Files.isRegularFile(cached)) {
            try {
                CompoundTag nbt = NbtIo.readCompressed(cached, NbtAccounter.create(ModelLimits.MAX_NBT_BYTES));
                WANTED.remove(id);
                AvatarManager.setAvatar(id, nbt);
                return;
            } catch (IOException | RuntimeException e) {
                try {
                    Files.deleteIfExists(cached);
                } catch (IOException ignored) {
                }
            }
        }
        WANTED.put(id, new Wanted(entry.hash(), System.currentTimeMillis(), 1, false));
        ModelClient.request(id, entry.hash());
    }

    public static boolean sleeperReady(UUID owner, String hash) {
        if (!ModelLimits.validHash(hash)) return false;
        if (hash.equals(SLEEPERS.get(owner))) return true;
        if (WANTED.containsKey(owner) || !ModelClient.connected()) return false;
        Path cached = CacheAvatarLoader.getAvatarCacheDirectory().resolve(hash + ".nbt");
        if (Files.isRegularFile(cached)) {
            try {
                AvatarManager.setAvatar(owner, NbtIo.readCompressed(cached, NbtAccounter.create(ModelLimits.MAX_NBT_BYTES)));
                SLEEPERS.put(owner, hash);
                return true;
            } catch (IOException | RuntimeException e) {
                try {
                    Files.deleteIfExists(cached);
                } catch (IOException ignored) {
                }
            }
        }
        WANTED.put(owner, new Wanted(hash, System.currentTimeMillis(), 1, true));
        ModelClient.request(owner, hash);
        return false;
    }

    public static void hide(UUID id) {
        WANTED.remove(id);
        AvatarManager.clearAvatars(id);
        if (id.equals(ModelClient.localId())) {
            LocalAvatarLoader.loadAvatar(null, null);
            AvatarManager.localUploaded = true;
            uploadedHash = null;
        }
    }

    public static void receive(UUID owner, String hash, byte[] data) {
        Wanted wanted = WANTED.get(owner);
        if (wanted == null || !wanted.hash().equals(hash)) return;
        if (!wanted.sleeper()) {
            ModelEntry entry = ModelClient.entryOf(owner);
            if (entry == null || !entry.hash().equals(hash)) return;
        }
        if (!ModelHash.sha256(data).equals(hash)) return;
        WANTED.remove(owner);
        try {
            CompoundTag nbt = NbtIo.readCompressed(new ByteArrayInputStream(data), NbtAccounter.create(ModelLimits.MAX_NBT_BYTES));
            CacheAvatarLoader.save(hash, nbt);
            AvatarManager.setAvatar(owner, nbt);
            if (wanted.sleeper()) SLEEPERS.put(owner, hash);
        } catch (IOException | RuntimeException e) {
            ModelClient.say("A player's avatar could not be read.");
        }
    }

    private static void retryRequests() {
        if (WANTED.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Wanted> e : new ArrayList<>(WANTED.entrySet())) {
            Wanted w = e.getValue();
            if (now - w.sentAt() < REQUEST_RETRY_MS) continue;
            if (w.tries() >= REQUEST_TRIES) {
                WANTED.remove(e.getKey());
                continue;
            }
            WANTED.put(e.getKey(), new Wanted(w.hash(), now, w.tries() + 1, w.sleeper()));
            ModelClient.request(e.getKey(), w.hash());
        }
    }

    public static int permissionLevel() {
        return Configs.DEFAULT_PERMISSION_LEVEL.value;
    }

    public static void setPermissionLevel(int level) {
        Configs.DEFAULT_PERMISSION_LEVEL.value = level;
        Configs.DEFAULT_PERMISSION_LEVEL.tempValue = level;
        ConfigManager.saveConfig();
    }

    public static void reset() {
        WANTED.clear();
        SLEEPERS.clear();
        pendingName = null;
        uploadedHash = null;
    }
}
