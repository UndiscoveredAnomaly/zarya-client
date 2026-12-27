package dev.mirny.zarya.client.model;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.common.CpmBlob;
import dev.mirny.zarya.common.ModelEntry;
import dev.mirny.zarya.common.ModelHash;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

public final class CpmBridge {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] LOADERS = {"git", "gh", "p", "pb", "ms"};
    private static final long RESOURCE_WAIT_MS = 15000;
    private static final long REQUEST_RETRY_MS = 30000;
    private static final int CHECK_TICKS = 20;
    private static final int REQUEST_TRIES = 4;

    private record Wanted(String hash, long sentAt, int tries, String sleeperName) {
    }

    private static final Map<String, CompletableFuture<byte[]>> RESOURCES = new ConcurrentHashMap<>();
    private static final Map<UUID, Wanted> WANTED = new HashMap<>();
    private static final Map<UUID, String> HAVE = new HashMap<>();
    private static final Map<UUID, byte[]> GIVEN = new HashMap<>();
    private static final Map<UUID, String> SLEEPERS = new HashMap<>();
    private static String sentHash;
    private static byte[] sentData;
    private static int ticks;

    private CpmBridge() {
    }

    public static Path directory() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("player_models");
    }

    public static List<String> names() {
        List<String> names = new ArrayList<>();
        Path root = directory();
        if (!Files.isDirectory(root)) return names;
        for (Path file : FolderScan.files(root, 4)) {
            String fileName = file.getFileName().toString();
            if (!fileName.endsWith(".cpmmodel") || fileName.startsWith(".")) continue;
            String relative = root.relativize(file).toString().replace(File.separatorChar, '/');
            names.add(relative.substring(0, relative.length() - ".cpmmodel".length()));
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    static boolean use(String choice, String name) {
        Path root = directory().toAbsolutePath().normalize();
        Path file = root.resolve(name + ".cpmmodel").normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            ModelClient.say("There is no CPM model called '" + name + "'.");
            return false;
        }
        if (!ModelClient.connected()) {
            ModelClient.say("Join the server first.");
            return false;
        }
        byte[] blob;
        try {
            Class<?> type = Class.forName("com.tom.cpm.shared.io.ModelFile");
            Object model = type.getMethod("load", File.class).invoke(null, file.toFile());
            byte[] dataBlock = (byte[]) type.getMethod("getDataBlock").invoke(model);
            byte[] overflow = (byte[]) field(type, model, "overflowLocal");
            Object linkObject = field(type, model, "link");
            String link = linkObject == null ? "" : linkObject.toString();
            blob = CpmBlob.encode(dataBlock, overflow == null ? new byte[0] : overflow, link);
        } catch (ReflectiveOperationException | RuntimeException | IOException e) {
            LOGGER.error("Could not read the CPM model {}", name, e);
            ModelClient.say("The model '" + name + "' could not be read.");
            return false;
        }
        if (blob.length > ModelLimits.MAX_CPM) {
            ModelClient.say("Model '" + name + "' is " + (blob.length / 1024) + " KB; the limit is " + (ModelLimits.MAX_CPM / 1024) + " KB.");
            return false;
        }
        ModelClient.loaded(choice, ModelKind.CPM, name, blob);
        return true;
    }

    static void sent(String hash, byte[] data) {
        sentHash = hash;
        sentData = data;
    }

    public static void exportTooBig(Object gui, String reason, int size) {
        String text = reason.equals("model")
                ? "This model is " + (size / 1024) + " KB. The limit is " + (ModelLimits.MAX_CPM_DATA_BLOCK / 1024) + " KB."
                : "This model is too big for this export type.";
        try {
            Class.forName("com.tom.cpl.gui.UI").getMethod("displayMessagePopup", String.class, String.class).invoke(gui, "Model too big", text);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Could not show that a CPM export is too big", e);
        }
    }

    private static Object field(Class<?> type, Object model, String name) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(model);
    }

    public static void install() {
        try {
            Class<?> loaderClass = Class.forName("com.tom.cpm.shared.definition.ModelDefinitionLoader");
            Field loaders = loaderClass.getDeclaredField("LOADERS");
            loaders.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) loaders.get(null);
            Class<?> resourceLoader = Class.forName("com.tom.cpm.shared.config.ResourceLoader");
            for (String id : LOADERS) {
                map.put(id, Proxy.newProxyInstance(resourceLoader.getClassLoader(), new Class<?>[] {resourceLoader}, handler(id)));
            }
            warmConfig();
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Could not take over CPM's model links; they will load from the internet", e);
        }
    }

    private static void warmConfig() throws ReflectiveOperationException {
        Object config = Class.forName("com.tom.cpm.shared.config.ModConfig").getMethod("getCommonConfig").invoke(null);
        java.lang.reflect.Method getEntry = config.getClass().getMethod("getEntry", String.class);
        Class<?> keys = Class.forName("com.tom.cpm.shared.config.ConfigKeys");
        for (String name : new String[] {"GLOBAL_SETTINGS", "FRIEND_SETTINGS", "SERVER_SETTINGS", "SAFETY_PROFILES", "PLAYER_SETTINGS", "BLOCKED_LIST", "FRIEND_LIST"}) {
            try {
                getEntry.invoke(config, (String) keys.getField(name).get(null));
            } catch (NoSuchFieldException ignored) {
            }
        }
    }

    private static InvocationHandler handler(String id) {
        return (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> "ZaryaCpmLoader(" + id + ")";
                };
            }
            if (!method.getName().equals("loadResource")) return null;
            String key;
            if (args[0] instanceof String path) key = id + ":" + path;
            else key = args[0].toString();
            return await(key);
        };
    }

    private static byte[] await(String key) throws IOException {
        CompletableFuture<byte[]> future = RESOURCES.computeIfAbsent(key, k -> new CompletableFuture<>());
        try {
            return future.get(RESOURCE_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            throw new IOException("The model data did not arrive from the server");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted");
        } catch (ExecutionException e) {
            throw new IOException(e.getCause());
        }
    }

    private static void offer(String link, byte[] overflow) {
        CompletableFuture<byte[]> known = RESOURCES.get(link);
        if (known != null && known.isDone() && Arrays.equals(known.getNow(null), overflow)) return;
        if (known != null && !known.isDone()) known.complete(overflow);
        else RESOURCES.put(link, CompletableFuture.completedFuture(overflow));
        try {
            Object loader = loader();
            Field field = Class.forName("com.tom.cpm.shared.definition.ModelDefinitionLoader").getDeclaredField("linkCache");
            field.setAccessible(true);
            Object key = Class.forName("com.tom.cpm.shared.definition.Link").getConstructor(String.class).newInstance(link);
            Class.forName("com.google.common.cache.Cache").getMethod("invalidate", Object.class).invoke(field.get(loader), key);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not refresh CPM's cached link {}", link, e);
        }
    }

    public static void show(ModelEntry entry) {
        UUID owner = entry.player();
        if (!ModelLimits.validHash(entry.hash())) return;
        if (entry.hash().equals(HAVE.get(owner))) return;
        if (entry.hash().equals(sentHash) && owner.equals(ModelClient.localId())) {
            WANTED.remove(owner);
            wear(owner, sentHash, sentData);
            return;
        }
        WANTED.put(owner, new Wanted(entry.hash(), System.currentTimeMillis(), 1, null));
        ModelClient.request(owner, entry.hash());
    }

    public static void receive(UUID owner, String hash, byte[] data) {
        Wanted wanted = WANTED.get(owner);
        if (wanted == null || !wanted.hash().equals(hash)) return;
        if (wanted.sleeperName() == null) {
            ModelEntry entry = ModelClient.entryOf(owner);
            if (entry == null || !entry.hash().equals(hash)) return;
        }
        if (!ModelHash.sha256(data).equals(hash)) return;
        WANTED.remove(owner);
        try {
            CpmBlob blob = CpmBlob.decode(data);
            if (wanted.sleeperName() != null) {
                if (blob.overflow().length > 0) offer(blob.link(), blob.overflow());
                SLEEPERS.put(owner, give(owner, wanted.sleeperName(), blob.dataBlock()) ? hash : "!" + hash);
                return;
            }
        } catch (IOException e) {
            ModelClient.say("A player's model could not be read.");
            return;
        }
        wear(owner, hash, data);
    }

    private static void wear(UUID owner, String hash, byte[] data) {
        try {
            CpmBlob blob = CpmBlob.decode(data);
            if (blob.overflow().length > 0) offer(blob.link(), blob.overflow());
            HAVE.put(owner, hash);
            if (give(owner, "player", blob.dataBlock())) GIVEN.put(owner, blob.dataBlock());
        } catch (IOException e) {
            ModelClient.say("A player's model could not be read.");
        }
    }

    public static boolean sleeperReady(UUID owner, String name, String hash) {
        if (!ModelLimits.validHash(hash)) return false;
        if (GIVEN.containsKey(owner) && hash.equals(HAVE.get(owner))) return true;
        String state = SLEEPERS.get(owner);
        if (hash.equals(state)) return true;
        if (state != null && state.endsWith(hash)) return false;
        if (WANTED.containsKey(owner) || !ModelClient.connected()) return false;
        WANTED.put(owner, new Wanted(hash, System.currentTimeMillis(), 1, name));
        ModelClient.request(owner, hash);
        return false;
    }

    private static boolean give(UUID owner, String name, byte[] dataBlock) {
        try {
            Class.forName("com.tom.cpm.shared.definition.ModelDefinitionLoader").getMethod("setModel", Object.class, byte[].class, boolean.class)
                    .invoke(loader(), profile(owner, name), dataBlock, dataBlock != null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not give CPM the model of {}", owner, e);
            return false;
        }
    }

    private static Object loader() throws ReflectiveOperationException {
        Object access = Class.forName("com.tom.cpm.shared.MinecraftClientAccess").getMethod("get").invoke(null);
        return access.getClass().getMethod("getDefinitionLoader").invoke(access);
    }

    private static GameProfile profile(UUID owner, String name) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.level == null ? null : mc.level.getPlayerByUUID(owner);
        if (player != null) return player.getGameProfile();
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(owner);
        return info != null ? info.getProfile() : new GameProfile(owner, name);
    }

    private static void giveAgain() {
        for (Map.Entry<UUID, byte[]> e : new ArrayList<>(GIVEN.entrySet())) {
            try {
                Object held = Class.forName("com.tom.cpm.shared.definition.ModelDefinitionLoader").getMethod("getModel", Object.class)
                        .invoke(loader(), profile(e.getKey(), "player"));
                if (held == null && !give(e.getKey(), "player", e.getValue())) GIVEN.remove(e.getKey());
            } catch (ReflectiveOperationException | RuntimeException ex) {
                LOGGER.warn("Could not check the CPM model of {}", e.getKey(), ex);
                GIVEN.remove(e.getKey());
            }
        }
    }

    public static void tick() {
        if (++ticks % CHECK_TICKS == 0) giveAgain();
        if (WANTED.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Wanted> e : new ArrayList<>(WANTED.entrySet())) {
            Wanted w = e.getValue();
            if (now - w.sentAt() < REQUEST_RETRY_MS) continue;
            if (w.tries() >= REQUEST_TRIES) {
                WANTED.remove(e.getKey());
                continue;
            }
            WANTED.put(e.getKey(), new Wanted(w.hash(), now, w.tries() + 1, w.sleeperName()));
            ModelClient.request(e.getKey(), w.hash());
        }
    }

    public static void forget(UUID owner) {
        WANTED.remove(owner);
        HAVE.remove(owner);
        if (GIVEN.remove(owner) == null) return;
        SLEEPERS.remove(owner);
        give(owner, "player", null);
    }

    public static void reset() {
        WANTED.clear();
        HAVE.clear();
        GIVEN.clear();
        sentHash = null;
        sentData = null;
        SLEEPERS.clear();
        RESOURCES.clear();
    }
}
