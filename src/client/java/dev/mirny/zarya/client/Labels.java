package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Vector3f;

final class Labels {
    private static final double RANGE = 40;
    private static final int VERTEX = 5;
    private static final int QUAD = 4 * VERTEX + 4;
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final Map<String, Map<String, List<Group>>> CACHE = new HashMap<>();

    private record Group(boolean glow, float[] data) {
    }

    private Labels() {
    }

    static void clear() {
        CACHE.clear();
    }

    static boolean has(String model) {
        return !of(model).isEmpty();
    }

    static void draw(String model, String part, PoseStack.Pose pose, MultiBufferSource buffers, int light) {
        draw(model, part, pose, buffers, light, 0, 0, 0);
    }

    static void draw(String model, String part, PoseStack.Pose pose, MultiBufferSource buffers, int light,
                     float dx, float dy, float dz) {
        List<Group> groups = of(model).get(part);
        if (groups == null || ShaderPacks.shadowPass()) return;
        Vector3f point = new Vector3f();
        float[] first = groups.get(0).data;
        if (pose.pose().transformPosition(first[0] + dx, first[1] + dy, first[2] + dz, point).length() > RANGE) return;
        write(groups, pose, buffers, light, dx, dy, dz);
    }

    static void item(String model, String part, PoseStack.Pose pose, MultiBufferSource buffers, int light) {
        List<Group> groups = of(model).get(part);
        if (groups != null) write(groups, pose, buffers, light, 0, 0, 0);
    }

    private static void write(List<Group> groups, PoseStack.Pose pose, MultiBufferSource buffers, int light,
                              float dx, float dy, float dz) {
        RenderType type = ShaderPacks.inUse() ? ZaryaRenderTypes.plainLabels() : ZaryaRenderTypes.labels();
        VertexConsumer vc = buffers.getBuffer(type);
        Vector3f normal = new Vector3f();
        for (Group group : groups) {
            float[] data = group.data;
            int packed = group.glow ? LightTexture.FULL_BRIGHT : light;
            for (int q = 0; q < data.length; q += QUAD) {
                int color = Float.floatToRawIntBits(data[q + 4 * VERTEX]);
                if (!group.glow) {
                    pose.transformNormal(data[q + 4 * VERTEX + 1], data[q + 4 * VERTEX + 2], data[q + 4 * VERTEX + 3], normal);
                    color = shade(color, normal);
                }
                for (int v = 0; v < 4; v++) {
                    int i = q + v * VERTEX;
                    vc.addVertex(pose, data[i] + dx, data[i + 1] + dy, data[i + 2] + dz)
                            .setColor(color)
                            .setUv(data[i + 3], data[i + 4])
                            .setLight(packed);
                }
            }
        }
    }

    private static int shade(int argb, Vector3f normal) {
        float x = normal.x * normal.x;
        float y = normal.y * normal.y;
        float z = normal.z * normal.z;
        float sum = x + y + z;
        float factor = sum == 0 ? 1 : (x * 0.6F + y * (normal.y > 0 ? 1F : 0.5F) + z * 0.8F) / sum;
        int r = (int) ((argb >> 16 & 255) * factor);
        int g = (int) ((argb >> 8 & 255) * factor);
        int b = (int) ((argb & 255) * factor);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static Map<String, List<Group>> of(String model) {
        Map<String, List<Group>> cached = CACHE.get(model);
        if (cached == null) {
            cached = load(model);
            CACHE.put(model, cached);
        }
        return cached;
    }

    private static Map<String, List<Group>> load(String model) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "labels/" + model + ".bin");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
        if (resource.isEmpty()) return Map.of();
        try (InputStream raw = resource.get().open();
             DataInputStream in = new DataInputStream(new BufferedInputStream(raw))) {
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!new String(magic, java.nio.charset.StandardCharsets.US_ASCII).equals("ZLBL")) {
                throw new IOException("Not a label file: " + file);
            }
            in.readInt();
            int count = in.readInt();
            Map<String, List<Group>> parts = new HashMap<>();
            for (int g = 0; g < count; g++) {
                String part = in.readUTF();
                boolean glow = in.readByte() != 0;
                float[] data = new float[in.readInt() * QUAD];
                for (int q = 0; q < data.length; q += QUAD) {
                    for (int i = 0; i < 4 * VERTEX; i++) data[q + i] = in.readFloat();
                    data[q + 4 * VERTEX] = Float.intBitsToFloat(in.readInt());
                    for (int i = 1; i < 4; i++) data[q + 4 * VERTEX + i] = in.readFloat();
                }
                parts.computeIfAbsent(part, p -> new ArrayList<>()).add(new Group(glow, data));
            }
            return parts;
        } catch (IOException e) {
            LOGGER.error("Cannot load the labels of {}", model, e);
            return Map.of();
        }
    }
}
