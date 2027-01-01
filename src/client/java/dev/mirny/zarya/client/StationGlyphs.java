package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.panel.Station;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;

final class StationGlyphs {
    private static final float CAP = 0.72F;
    private static float[][] glyphs;

    private StationGlyphs() {
    }

    static void clear() {
        glyphs = null;
    }

    private static float[][] glyphs() {
        if (glyphs != null) return glyphs;
        float[][] out = new float[128][];
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "labels/station.glyphs");
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Minecraft.getInstance().getResourceManager().open(file), StandardCharsets.UTF_8))) {
            for (String line = in.readLine(); line != null; line = in.readLine()) {
                String[] f = line.split("\t");
                float[] g = new float[9];
                for (int i = 0; i < 9; i++) g[i] = Float.parseFloat(f[i + 1]);
                out[Integer.parseInt(f[0])] = g;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
        glyphs = out;
        return out;
    }

    private static float advance(char c) {
        float[] g = c < 128 ? glyphs()[c] : null;
        return g == null ? 0.38F : g[0];
    }

    static void draw(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane, String text, float a, float b, float size, float h, float widest, int argb) {
        float em = size / CAP;
        float width = 0;
        for (int i = 0; i < text.length(); i++) width += advance(text.charAt(i));
        if (width * em > widest) em = widest / width;
        float x = a - width * em / 2;
        float base = b - em * CAP / 2;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            float[] g = c < 128 ? glyphs()[c] : null;
            if (g != null && g[3] > g[1]) {
                corner(vc, pose, plane, x + g[1] * em, base + g[4] * em, h, g[5], g[8], argb);
                corner(vc, pose, plane, x + g[3] * em, base + g[4] * em, h, g[7], g[8], argb);
                corner(vc, pose, plane, x + g[3] * em, base + g[2] * em, h, g[7], g[6], argb);
                corner(vc, pose, plane, x + g[1] * em, base + g[2] * em, h, g[5], g[6], argb);
            }
            x += advance(c) * em;
        }
    }

    private static void corner(VertexConsumer vc, PoseStack.Pose pose, Station.Plane plane, float a, float b, float h, float u, float v, int argb) {
        vc.addVertex(pose, plane.x(a), plane.y(b, h), plane.z(b, h)).setColor(argb).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
