package dev.mirny.zarya.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TartarusSealModel {
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("zarya_ntm", "textures/tartarus_seal/seal.png");
    private static final ResourceLocation OBJ = ResourceLocation.fromNamespaceAndPath("zarya_ntm", "models/tartarus_seal/seal.obj");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("zarya_ntm", "models/tartarus_seal/seal_animation.json");
    private static final int STRIDE = 8;

    private static TartarusSealModel loaded;
    private static boolean failed;

    private final Map<String, float[]> parts;
    private final List<Node> roots;
    private final Map<String, Transform[]> tracks;
    private final int length;
    private final int frames;

    private TartarusSealModel(Map<String, float[]> parts, List<Node> roots, Map<String, Transform[]> tracks, int length, int frames) {
        this.parts = parts;
        this.roots = roots;
        this.tracks = tracks;
        this.length = length;
        this.frames = frames;
    }

    static TartarusSealModel get() {
        if (loaded == null && !failed) {
            try {
                loaded = load();
            } catch (IOException | RuntimeException e) {
                failed = true;
                throw new IllegalStateException("Failed to load the Tartarus seal model", e);
            }
        }
        return loaded;
    }

    static void reset() {
        loaded = null;
        failed = false;
    }

    int lengthMillis() {
        return length;
    }

    void render(PoseStack pose, VertexConsumer vc, int light, double elapsedMillis, boolean reverse) {
        double clamped = Math.max(0, Math.min(length, elapsedMillis));
        float position = (float) ((reverse ? length - clamped : clamped) / length * (frames - 1));
        int first = Math.max(0, Math.min(frames - 1, (int) position));
        int next = Math.min(frames - 1, first + 1);
        float amount = position - first;
        Blend blend = new Blend();
        for (Node root : roots) draw(root, pose, vc, light, first, next, amount, blend);
    }

    private void draw(Node node, PoseStack pose, VertexConsumer vc, int light, int first, int next, float amount, Blend blend) {
        pose.pushPose();
        Transform[] track = tracks.get(node.name);
        pose.mulPose(track == null ? node.base : track[first].interpolate(track[next], amount, blend));
        float[] data = node.geometry == null ? null : parts.get(node.name);
        if (data != null) {
            PoseStack.Pose last = pose.last();
            for (int i = 0; i + STRIDE * 3 <= data.length; i += STRIDE * 3) {
                for (int v = 0; v < 4; v++) {
                    int o = i + Math.min(v, 2) * STRIDE;
                    vc.addVertex(last, data[o], data[o + 1], data[o + 2])
                            .setColor(0xFFFFFFFF)
                            .setUv(data[o + 3], data[o + 4])
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light)
                            .setNormal(last, data[o + 5], data[o + 6], data[o + 7]);
                }
            }
        }
        for (Node child : node.children) draw(child, pose, vc, light, first, next, amount, blend);
        pose.popPose();
    }

    private static TartarusSealModel load() throws IOException {
        Map<String, float[]> parts = readObj();
        int length;
        int frames;
        List<Node> roots;
        Map<String, Transform[]> tracks = new HashMap<>();
        try (BufferedReader reader = Minecraft.getInstance().getResourceManager().getResourceOrThrow(ANIMATION).openAsReader()) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            roots = nodes(root.getAsJsonArray("nodes"));
            JsonObject transforms = root.getAsJsonObject("transforms");
            if (transforms != null) {
                for (Map.Entry<String, JsonElement> entry : transforms.entrySet()) {
                    JsonArray list = entry.getValue().getAsJsonArray();
                    Transform[] values = new Transform[list.size()];
                    for (int i = 0; i < values.length; i++) values[i] = new Transform(list.get(i).getAsJsonArray());
                    tracks.put(entry.getKey(), values);
                }
            }
            length = root.get("length").getAsInt();
            frames = root.get("frames").getAsInt();
        }
        return new TartarusSealModel(parts, roots, tracks, length, frames);
    }

    private static Map<String, float[]> readObj() throws IOException {
        List<float[]> positions = new ArrayList<>();
        List<float[]> coords = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        Map<String, List<float[]>> faces = new LinkedHashMap<>();
        List<float[]> current = null;
        try (BufferedReader reader = Minecraft.getInstance().getResourceManager().getResourceOrThrow(OBJ).openAsReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("o ")) {
                    current = new ArrayList<>();
                    faces.put(line.substring(2).trim(), current);
                } else if (line.startsWith("v ")) {
                    positions.add(floats(line, 3));
                } else if (line.startsWith("vt ")) {
                    coords.add(floats(line, 2));
                } else if (line.startsWith("vn ")) {
                    normals.add(floats(line, 3));
                } else if (line.startsWith("f ") && current != null) {
                    String[] corners = line.substring(2).trim().split("\\s+");
                    float[][] built = new float[corners.length][];
                    for (int c = 0; c < corners.length; c++) {
                        String[] index = corners[c].split("/");
                        float[] p = positions.get(Integer.parseInt(index[0]) - 1);
                        float[] t = coords.get(Integer.parseInt(index[1]) - 1);
                        float[] n = normals.get(Integer.parseInt(index[2]) - 1);
                        built[c] = new float[]{p[0], p[1], p[2], t[0], 1F - t[1], n[0], n[1], n[2]};
                    }
                    for (int c = 1; c + 1 < built.length; c++) {
                        current.add(built[0]);
                        current.add(built[c]);
                        current.add(built[c + 1]);
                    }
                }
            }
        }
        Map<String, float[]> parts = new LinkedHashMap<>();
        for (Map.Entry<String, List<float[]>> entry : faces.entrySet()) {
            float[] flat = new float[entry.getValue().size() * STRIDE];
            int i = 0;
            for (float[] vertex : entry.getValue()) {
                System.arraycopy(vertex, 0, flat, i, STRIDE);
                i += STRIDE;
            }
            parts.put(entry.getKey(), flat);
        }
        return parts;
    }

    private static float[] floats(String line, int count) {
        String[] pieces = line.trim().split("\\s+");
        float[] out = new float[count];
        for (int i = 0; i < count; i++) out[i] = Float.parseFloat(pieces[i + 1]);
        return out;
    }

    private static List<Node> nodes(JsonArray values) {
        List<Node> result = new ArrayList<>();
        for (JsonElement value : values) result.add(node(value.getAsJsonObject()));
        return result;
    }

    private static Node node(JsonObject json) {
        float[] matrix = new float[16];
        JsonArray raw = json.getAsJsonArray("matrix");
        for (int i = 0; i < 16; i++) matrix[i] = raw.get(i).getAsFloat();
        String geometry = json.has("geometry") && !json.get("geometry").isJsonNull() ? json.get("geometry").getAsString() : null;
        return new Node(json.get("name").getAsString(), geometry, new Matrix4f().set(matrix), nodes(json.getAsJsonArray("children")));
    }

    private record Node(String name, String geometry, Matrix4f base, List<Node> children) {
    }

    private static final class Blend {
        private final Vector3f translation = new Vector3f();
        private final Vector3f scale = new Vector3f();
        private final Quaternionf rotation = new Quaternionf();
        private final Quaternionf target = new Quaternionf();
        private final Matrix4f matrix = new Matrix4f();
    }

    private static final class Transform {
        private final Vector3f translation;
        private final Vector3f scale;
        private final Quaternionf rotation;

        private Transform(JsonArray values) {
            float[] raw = new float[values.size()];
            for (int i = 0; i < raw.length; i++) raw[i] = values.get(i).getAsFloat();
            float sx = length(raw, 0);
            float sy = length(raw, 4);
            float sz = length(raw, 8);
            float[] unit = raw.clone();
            for (int i = 0; i < 3; i++) unit[i] /= sx;
            for (int i = 4; i < 7; i++) unit[i] /= sy;
            for (int i = 8; i < 11; i++) unit[i] /= sz;
            translation = new Vector3f(raw[3], raw[7], raw[11]);
            scale = new Vector3f(sx, sy, sz);
            rotation = new Matrix4f().set(unit).transpose().getNormalizedRotation(new Quaternionf());
        }

        private static float length(float[] v, int o) {
            return (float) Math.sqrt(v[o] * v[o] + v[o + 1] * v[o + 1] + v[o + 2] * v[o + 2]);
        }

        private Matrix4f interpolate(Transform other, float amount, Blend into) {
            translation.lerp(other.translation, amount, into.translation);
            scale.lerp(other.scale, amount, into.scale);
            Quaternionf target = into.target.set(other.rotation);
            double dot = rotation.dot(target);
            if (dot < 0) {
                target.set(-target.x, -target.y, -target.z, -target.w);
                dot = -dot;
            }
            Quaternionf quat = into.rotation;
            if (dot > 0.9999999) {
                quat.set(rotation.x + amount * (target.x - rotation.x), rotation.y + amount * (target.y - rotation.y),
                        rotation.z + amount * (target.z - rotation.z), rotation.w + amount * (target.w - rotation.w)).normalize();
            } else {
                double theta0 = Math.acos(dot);
                double theta = theta0 * amount;
                float a = (float) (Math.cos(theta) - dot * Math.sin(theta) / Math.sin(theta0));
                float b = (float) (Math.sin(theta) / Math.sin(theta0));
                quat.set(a * rotation.x + b * target.x, a * rotation.y + b * target.y, a * rotation.z + b * target.z, a * rotation.w + b * target.w);
            }
            return compose(into.matrix, quat, into.scale, into.translation);
        }

        private static Matrix4f compose(Matrix4f out, Quaternionf q, Vector3f s, Vector3f t) {
            float x = q.x;
            float y = q.y;
            float z = q.z;
            float w = q.w;
            return out.set(
                    (1F - 2F * y * y - 2F * z * z) * s.x, (2F * x * y + 2F * z * w) * s.y, (2F * x * z - 2F * y * w) * s.z, 0F,
                    (2F * x * y - 2F * z * w) * s.x, (1F - 2F * x * x - 2F * z * z) * s.y, (2F * y * z + 2F * x * w) * s.z, 0F,
                    (2F * x * z + 2F * y * w) * s.x, (2F * y * z - 2F * x * w) * s.y, (1F - 2F * x * x - 2F * y * y) * s.z, 0F,
                    t.x, t.y, t.z, 1F);
        }
    }
}
