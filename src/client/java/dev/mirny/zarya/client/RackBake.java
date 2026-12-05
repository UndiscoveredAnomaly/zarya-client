package dev.mirny.zarya.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class RackBake {
    static final String NOT_BAKED = "lcd_";

    static final int LIGHT_FLOOR = 9 << 4;
    static final int LIGHT_FULL = (15 << 4) | (15 << 20);

    static final int STRIDE = 8;

    private RackBake() {
    }

    static final class Quad {
        final float[] xyz = new float[12];
        final float[] uv = new float[8];
        final float[] normal = new float[3];
        final int face;
        final int texture;

        Quad(int face, int texture) {
            this.face = face;
            this.texture = texture;
        }
    }

    static int turns(float yRot) {
        return Math.floorMod(Math.round((180F - yRot) / 90F), 4);
    }

    static List<Quad> quads(float[][] perTexture, int turns, boolean upper) {
        int cos = new int[]{1, 0, -1, 0}[turns & 3];
        int sin = new int[]{0, 1, 0, -1}[turns & 3];
        List<Quad> out = new ArrayList<>();
        float[] x = new float[4];
        float[] y = new float[4];
        float[] z = new float[4];
        for (int t = 0; t < perTexture.length; t++) {
            float[] data = perTexture[t];
            for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
                float centre = 0;
                for (int v = 0; v < 4; v++) {
                    int i = q + v * 5;
                    float dx = data[i] / 16F - 0.5F;
                    float dz = data[i + 2] / 16F - 0.5F;
                    x[v] = 0.5F + dx * cos + dz * sin;
                    z[v] = 0.5F - dx * sin + dz * cos;
                    y[v] = data[i + 1] / 16F;
                    centre += y[v] / 4;
                }
                if ((centre >= 1F) != upper) continue;
                float nx = data[q + 20] * cos + data[q + 22] * sin;
                float nz = -data[q + 20] * sin + data[q + 22] * cos;
                float ny = data[q + 21];
                Quad quad = new Quad(nearestFace(nx, ny, nz), t);
                quad.normal[0] = nx;
                quad.normal[1] = ny;
                quad.normal[2] = nz;
                boolean flip = windingAgainst(x, y, z, nx, ny, nz);
                for (int k = 0; k < 4; k++) {
                    int v = flip ? (4 - k) % 4 : k;
                    int i = q + v * 5;
                    quad.xyz[k * 3] = x[v];
                    quad.xyz[k * 3 + 1] = y[v] - (upper ? 1F : 0F);
                    quad.xyz[k * 3 + 2] = z[v];
                    quad.uv[k * 2] = data[i + 3];
                    quad.uv[k * 2 + 1] = data[i + 4];
                }
                out.add(quad);
            }
        }
        return out;
    }

    private static boolean windingAgainst(float[] x, float[] y, float[] z, float nx, float ny, float nz) {
        float ax = x[2] - x[0], ay = y[2] - y[0], az = z[2] - z[0];
        float bx = x[3] - x[1], by = y[3] - y[1], bz = z[3] - z[1];
        float cx = ay * bz - az * by;
        float cy = az * bx - ax * bz;
        float cz = ax * by - ay * bx;
        return cx * nx + cy * ny + cz * nz < 0;
    }

    private static int nearestFace(float nx, float ny, float nz) {
        float ax = Math.abs(nx), ay = Math.abs(ny), az = Math.abs(nz);
        if (ay >= ax && ay >= az) return ny > 0 ? 1 : 0;
        if (az >= ax) return nz > 0 ? 3 : 2;
        return nx > 0 ? 5 : 4;
    }

    static int[] vertices(Quad quad, float[] crop, float[] sprite, int light) {
        int[] out = new int[4 * STRIDE];
        int normal = packNormal(quad.normal[0]) | packNormal(quad.normal[1]) << 8 | packNormal(quad.normal[2]) << 16;
        for (int v = 0; v < 4; v++) {
            int o = v * STRIDE;
            out[o] = Float.floatToRawIntBits(quad.xyz[v * 3]);
            out[o + 1] = Float.floatToRawIntBits(quad.xyz[v * 3 + 1]);
            out[o + 2] = Float.floatToRawIntBits(quad.xyz[v * 3 + 2]);
            out[o + 3] = 0xFFFFFFFF;
            out[o + 4] = Float.floatToRawIntBits(into(quad.uv[v * 2], crop[0], crop[2], sprite[0], sprite[2]));
            out[o + 5] = Float.floatToRawIntBits(into(quad.uv[v * 2 + 1], crop[1], crop[3], sprite[1], sprite[3]));
            out[o + 6] = light;
            out[o + 7] = normal;
        }
        return out;
    }

    static float into(float coordinate, float cropLo, float cropHi, float spriteLo, float spriteHi) {
        float f = (coordinate - cropLo) / (cropHi - cropLo);
        f = Math.max(0F, Math.min(1F, f));
        return spriteLo + (spriteHi - spriteLo) * f;
    }

    private static int packNormal(float n) {
        return Math.round(Math.max(-1F, Math.min(1F, n)) * 127F) & 0xFF;
    }

    record Sprite(String texture, String sprite, float u0, float v0, float u1, float v1) {
        float[] crop() {
            return new float[]{u0, v0, u1, v1};
        }
    }

    static Map<String, Sprite> parseAtlas(Iterable<String> lines) {
        Map<String, Sprite> out = new LinkedHashMap<>();
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] f = line.split("\t");
            if (f.length != 6) throw new IllegalArgumentException("Bad atlas line: " + line);
            out.put(f[0], new Sprite(f[0], f[1], Float.parseFloat(f[2]), Float.parseFloat(f[3]), Float.parseFloat(f[4]), Float.parseFloat(f[5])));
        }
        return out;
    }
}
