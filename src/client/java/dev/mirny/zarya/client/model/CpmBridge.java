package dev.mirny.zarya.client.model;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

public final class CpmBridge {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] LOADERS = {"git", "gh", "p", "pb", "ms"};
    private static final long RESOURCE_WAIT_MS = 15000;
    private static final long REQUEST_RETRY_MS = 8000;
    private static final int REQUEST_TRIES = 4;

    private record Wanted(String hash, long sentAt, int tries, String sleeperName) {
    }

    private static final Map<String, CompletableFuture<byte[]>> RESOURCES = new ConcurrentHashMap<>();
    private static final Map<UUID, Wanted> WANTED = new HashMap<>();
    private static final Map<UUID, String> HAVE = new HashMap<>();
    private static final Map<UUID, String> LINKS = new HashMap<>();
    private static final Map<UUID, String> SLEEPERS = new HashMap<>();
    private static String lastName;

    private CpmBridge() {
    }

    public static Path directory() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("player_models");
    }

    public static List<String> names() {
        List<String> names = new ArrayList<>();
        Path root = directory();
        if (!Files.isDirectory(root)) return names;
        try (Stream<Path> files = Files.walk(root, 4)) {
            files.filter(Files::isRegularFile).forEach(file -> {
                String fileName = file.getFileName().toString();
                if (!fileName.endsWith(".cpmmodel") || fileName.startsWith(".")) return;
                String relative = root.relativize(file).toString().replace(File.separatorChar, '/');
                names.add(relative.substring(0, relative.length() - ".cpmmodel".length()));
            });
        } catch (IOException e) {
            return names;
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    public static String lastName() {
        return lastName;
    }

    public static void use(String name) {
        Path root = directory().toAbsolutePath().normalize();
        Path file = root.resolve(name + ".cpmmodel").normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            ModelClient.say("There is no CPM model called '" + name + "'. Try /model list.");
            return;
        }
        if (!ModelClient.connected()) {
            ModelClient.say("Join the server first.");
            return;
        }
        byte[] blob;
        String link;
        byte[] overflow;
        try {
            Class<?> type = Class.forName("com.tom.cpm.shared.io.ModelFile");
            Object model = type.getMethod("load", File.class).invoke(null, file.toFile());
            byte[] dataBlock = (byte[]) type.getMethod("getDataBlock").invoke(model);
            overflow = (byte[]) field(type, model, "overflowLocal");
            Object linkObject = field(type, model, "link");
            link = linkObject == null ? "" : linkObject.toString();
            blob = CpmBlob.encode(dataBlock, overflow == null ? new byte[0] : overflow, link);
        } catch (ReflectiveOperationException | RuntimeException | IOException e) {
            LOGGER.error("Could not read the CPM model {}", name, e);
            ModelClient.say("The model '" + name + "' could not be read.");
            return;
        }
        if (blob.length > ModelLimits.MAX_CPM) {
            ModelClient.say("Model '" + name + "' is " + (blob.length / 1024) + " KB; the limit is " + (ModelLimits.MAX_CPM / 1024) + " KB.");
            return;
        }
        lastName = name;
        if (overflow != null && overflow.length > 0) offer(link, overflow);
        ModelClient.say("Uploading model '" + name + "'...");
        ModelClient.upload(ModelKind.CPM, name, blob);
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
        CompletableFuture<byte[]> pending = RESOURCES.get(link);
        if (pending != null && !pending.isDone()) pending.complete(overflow);
        else RESOURCES.put(link, CompletableFuture.completedFuture(overflow));
    }

    private static void expect(String link) {
        RESOURCES.put(link, new CompletableFuture<>());
        try {
            Object access = Class.forName("com.tom.cpm.shared.MinecraftClientAccess").getMethod("get").invoke(null);
            Object loader = access.getClass().getMethod("getDefinitionLoader").invoke(access);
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
        String old = LINKS.get(owner);
        if (old != null) expect(old);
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
            HAVE.put(owner, hash);
            if (blob.overflow().length > 0) {
                LINKS.put(owner, blob.link());
                offer(blob.link(), blob.overflow());
            }
        } catch (IOException e) {
            ModelClient.say("A player's model could not be read.");
        }
    }

    public static boolean sleeperReady(UUID owner, String name, String hash) {
        if (!ModelLimits.validHash(hash)) return false;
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
            Object access = Class.forName("com.tom.cpm.shared.MinecraftClientAccess").getMethod("get").invoke(null);
            Object loader = access.getClass().getMethod("getDefinitionLoader").invoke(access);
            Object profile = new com.mojang.authlib.GameProfile(owner, name);
            Class.forName("com.tom.cpm.shared.definition.ModelDefinitionLoader").getMethod("setModel", Object.class, byte[].class, boolean.class).invoke(loader, profile, dataBlock, true);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not give CPM the model of the sleeping body of {}", name, e);
            return false;
        }
    }

    public static void tick() {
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
    }

    public static void reset() {
        WANTED.clear();
        HAVE.clear();
        LINKS.clear();
        SLEEPERS.clear();
        RESOURCES.clear();
    }
}
