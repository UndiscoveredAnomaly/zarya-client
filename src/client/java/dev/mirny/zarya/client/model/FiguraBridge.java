package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.ModelEntry;
import dev.mirny.zarya.common.ModelHash;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;
import dev.mirny.zarya.net.ModelPingSendPayload;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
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
    private static final long REQUEST_RETRY_MS = 30000;
    private static final long BRING_BACK_MS = 5000;
    private static final int REQUEST_TRIES = 4;

    private record Wanted(String hash, long sentAt, int tries, boolean sleeper) {
    }

    private static final Map<UUID, Wanted> WANTED = new HashMap<>();
    private static final Map<UUID, String> SLEEPERS = new HashMap<>();
    private static final Set<UUID> MISSING = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> BROUGHT_BACK = new HashMap<>();
    private static String pendingChoice;
    private static String pendingName;
    private static long pendingDeadline;
    private static boolean trying;
    private static Avatar sentAvatar;
    private static String shownHash;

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
        } catch (IOException | UncheckedIOException e) {
            return names;
        }
        return names;
    }

    static boolean use(String choice, String name) {
        Path root = avatarDirectory().toAbsolutePath().normalize();
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root) || path.equals(root) || !Files.isDirectory(path)) {
            ModelClient.say("There is no avatar folder called '" + name + "'.");
            return false;
        }
        startTrying();
        pendingChoice = choice;
        pendingName = name;
        pendingDeadline = System.currentTimeMillis() + COMPILE_TIMEOUT_MS;
        AvatarManager.loadLocalAvatar(path);
        ModelClient.say("Loading avatar '" + name + "'...");
        return true;
    }

    private static void startTrying() {
        trying = true;
        shownHash = null;
        sentAvatar = null;
        WANTED.remove(ModelClient.localId());
    }

    public static void tick() {
        retryRequests();
        bringBack();
        if (pendingName == null) return;
        String error = LocalAvatarLoader.getLoadError();
        if (error != null) {
            ModelClient.say("Avatar '" + pendingName + "' failed to load: " + error);
            fail();
            return;
        }
        Avatar avatar = AvatarManager.getLoadedAvatar(ModelClient.localId());
        if (avatar != null && avatar.nbt != null && avatar.loaded) {
            if (avatar.scriptError) {
                ModelClient.say("Avatar '" + pendingName + "' has script errors. Fix them and run /model reload.");
                fail();
                return;
            }
            String name = pendingName;
            byte[] data = pack(avatar, name);
            if (data == null) {
                fail();
                return;
            }
            pendingName = null;
            ModelClient.loaded(pendingChoice, ModelKind.FIGURA, name, data);
        } else if (System.currentTimeMillis() > pendingDeadline) {
            ModelClient.say("Avatar '" + pendingName + "' took too long to load.");
            fail();
        }
    }

    private static void fail() {
        pendingName = null;
        ModelClient.loadFailed();
    }

    public static void uploadAvatar(Avatar avatar) {
        if (avatar == null || avatar.nbt == null) return;
        String name = avatar.name == null || avatar.name.isBlank() ? "avatar" : avatar.name;
        byte[] data = pack(avatar, name);
        if (data == null) return;
        if (ModelClient.picking()) {
            ModelClient.say("Another model is still uploading.");
            return;
        }
        if (!ModelClient.offer("figura:" + name, ModelKind.FIGURA, name, data)) ModelClient.say("Wait a few seconds between uploads.");
    }

    private static byte[] pack(Avatar avatar, String name) {
        if (!ModelClient.connected()) {
            ModelClient.say("Join the server first.");
            return null;
        }
        byte[] data;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.writeCompressed(avatar.nbt, out);
            data = out.toByteArray();
        } catch (IOException e) {
            ModelClient.say("Could not pack avatar '" + name + "'.");
            return null;
        }
        if (data.length > ModelLimits.MAX_FIGURA) {
            ModelClient.say("Avatar '" + name + "' is " + (data.length / 1024) + " KB; the limit is " + (ModelLimits.MAX_FIGURA / 1024) + " KB.");
            return null;
        }
        return data;
    }

    private static void stopWatchingFiles() {
        LocalAvatarLoader.loadAvatar(null, null);
        AvatarManager.localUploaded = true;
    }

    static void sent() {
        startTrying();
        stopWatchingFiles();
        sentAvatar = AvatarManager.getLoadedAvatar(ModelClient.localId());
    }

    static void kept(String hash) {
        stopWatchingFiles();
        trying = false;
        shownHash = hash;
    }

    static void accepted(String hash) {
        trying = false;
        shownHash = sentAvatar != null && AvatarManager.getLoadedAvatar(ModelClient.localId()) == sentAvatar ? hash : null;
        sentAvatar = null;
    }

    static void restore() {
        if (!trying) return;
        trying = false;
        pendingName = null;
        sentAvatar = null;
        shownHash = null;
        stopWatchingFiles();
        AvatarManager.clearAvatars(ModelClient.localId());
    }

    public static void deleteAvatar() {
        ModelClient.pick("", true);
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
        if (id.equals(ModelClient.localId()) && (trying || entry.hash().equals(shownHash))) return;
        fetch(id, entry.hash());
    }

    private static void fetch(UUID id, String hash) {
        Path cached = CacheAvatarLoader.getAvatarCacheDirectory().resolve(hash + ".nbt");
        if (Files.isRegularFile(cached)) {
            try {
                CompoundTag nbt = NbtIo.readCompressed(cached, NbtAccounter.create(ModelLimits.MAX_NBT_BYTES));
                WANTED.remove(id);
                put(id, hash, nbt);
                return;
            } catch (IOException | RuntimeException e) {
                try {
                    Files.deleteIfExists(cached);
                } catch (IOException ignored) {
                }
            }
        }
        WANTED.put(id, new Wanted(hash, System.currentTimeMillis(), 1, false));
        ModelClient.request(id, hash);
    }

    private static void put(UUID id, String hash, CompoundTag nbt) {
        AvatarManager.setAvatar(id, nbt);
        if (id.equals(ModelClient.localId())) shownHash = hash;
    }

    public static void missing(UUID id) {
        MISSING.add(id);
    }

    private static void bringBack() {
        if (MISSING.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (UUID id : new ArrayList<>(MISSING)) {
            Long last = BROUGHT_BACK.get(id);
            if (last != null && now - last < BRING_BACK_MS) continue;
            MISSING.remove(id);
            if (WANTED.containsKey(id) || AvatarManager.getLoadedAvatar(id) != null) continue;
            if (trying && id.equals(ModelClient.localId())) continue;
            ModelEntry entry = ModelClient.entryOf(id);
            if (entry != null && entry.kind() == ModelKind.FIGURA && ModelLimits.validHash(entry.hash())) {
                BROUGHT_BACK.put(id, now);
                fetch(id, entry.hash());
            } else if (SLEEPERS.remove(id) != null) {
                BROUGHT_BACK.put(id, now);
            }
        }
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
            stopWatchingFiles();
            shownHash = null;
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
            put(owner, hash, nbt);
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
        MISSING.clear();
        BROUGHT_BACK.clear();
        pendingName = null;
        trying = false;
        sentAvatar = null;
        shownHash = null;
    }

    static void reloadSounds() {
        AvatarManager.executeAll("zaryaReloadSounds", avatar -> ((ReloadableSounds) (Object) avatar).zarya$reloadSounds());
    }

    public static float[] storedNumbers(UUID player, String... keys) {
        Avatar avatar = AvatarManager.getLoadedAvatar(player);
        if (avatar == null || avatar.luaRuntime == null || avatar.luaRuntime.avatar_meta == null) return null;
        try {
            Object meta = avatar.luaRuntime.avatar_meta;
            Object table = meta.getClass().getField("storedStuff").get(meta);
            float[] values = new float[keys.length];
            for (int i = 0; i < keys.length; i++) {
                Object value = table.getClass().getMethod("get", String.class).invoke(table, keys[i]);
                if (!(boolean) value.getClass().getMethod("isnumber").invoke(value)) return null;
                values[i] = (float) value.getClass().getMethod("tofloat").invoke(value);
            }
            return values;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
