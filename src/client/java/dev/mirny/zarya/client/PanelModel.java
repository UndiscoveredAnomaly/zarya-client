package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

final class PanelModel {
    static final int QUAD = 23;

    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final Map<String, PanelModel> CACHE = new HashMap<>();

    final ResourceLocation[] textures;
    final String[] textureNames;
    final boolean[] emissive;
    final String[] partNames;
    final float[][][] parts;
    private final Map<String, Integer> partIndex = new HashMap<>();

    private PanelModel(ResourceLocation[] textures, String[] textureNames, boolean[] emissive, String[] partNames, float[][][] parts) {
        this.textures = textures;
        this.textureNames = textureNames;
        this.emissive = emissive;
        this.partNames = partNames;
        this.parts = parts;
        for (int i = 0; i < partNames.length; i++) partIndex.put(partNames[i], i);
    }

    int part(String name) {
        return partIndex.getOrDefault(name, -1);
    }

    static PanelModel get(String id) {
        if (!CACHE.containsKey(id)) {
            PanelModel loaded = null;
            try {
                loaded = load(id);
            } catch (RuntimeException e) {
                LOGGER.error("Cannot draw console {}", id, e);
            }
            CACHE.put(id, loaded);
        }
        return CACHE.get(id);
    }

    static void clear() {
        CACHE.clear();
    }

    static PanelModel load(String id) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "panels/" + id + ".bin");
        try (InputStream raw = Minecraft.getInstance().getResourceManager().open(file);
             DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(raw))) {
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!new String(magic, java.nio.charset.StandardCharsets.US_ASCII).equals("ZPNL")) {
                throw new IOException("Not a panel model: " + file);
            }
            in.readInt();
            int textureCount = in.readInt();
            ResourceLocation[] textures = new ResourceLocation[textureCount];
            String[] textureNames = new String[textureCount];
            boolean[] emissive = new boolean[textureCount];
            for (int t = 0; t < textureCount; t++) {
                String name = in.readUTF();
                textureNames[t] = name;
                textures[t] = name.contains(":") ? ResourceLocation.parse(name)
                        : ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/panel/" + id + "/" + name + ".png");
                emissive[t] = in.readByte() != 0;
            }
            int partCount = in.readInt();
            String[] names = new String[partCount];
            float[][][] parts = new float[partCount][textureCount][];
            for (int p = 0; p < partCount; p++) {
                names[p] = in.readUTF();
                for (int t = 0; t < textureCount; t++) {
                    float[] quads = new float[in.readInt() * QUAD];
                    for (int i = 0; i < quads.length; i++) quads[i] = in.readFloat();
                    parts[p][t] = quads;
                }
            }
            return new PanelModel(textures, textureNames, emissive, names, parts);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load panel model " + id, e);
        }
    }
}
