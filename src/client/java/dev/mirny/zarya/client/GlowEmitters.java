package dev.mirny.zarya.client;

final class GlowEmitters {
    static final int STRIDE = 4;
    private static final int MAX_VERTICES = 1 << 17;

    private float[] data = new float[STRIDE * 1024];
    private int vertices;

    void clear() {
        vertices = 0;
    }

    boolean isEmpty() {
        return vertices == 0;
    }

    int vertexCount() {
        return vertices;
    }

    float x(int i) {
        return data[i * STRIDE];
    }

    float y(int i) {
        return data[i * STRIDE + 1];
    }

    float z(int i) {
        return data[i * STRIDE + 2];
    }

    int argb(int i) {
        return Float.floatToRawIntBits(data[i * STRIDE + 3]);
    }

    void addQuads(float[] matrix, float[] quads, int argb) {
        for (int q = 0; q + PanelModel.QUAD <= quads.length; q += PanelModel.QUAD) {
            if (vertices + 4 > MAX_VERTICES) return;
            ensure(4);
            for (int v = 0; v < 4; v++) {
                int i = q + v * 5;
                float x = quads[i];
                float y = quads[i + 1];
                float z = quads[i + 2];
                int o = vertices * STRIDE;
                data[o] = matrix[0] * x + matrix[4] * y + matrix[8] * z + matrix[12];
                data[o + 1] = matrix[1] * x + matrix[5] * y + matrix[9] * z + matrix[13];
                data[o + 2] = matrix[2] * x + matrix[6] * y + matrix[10] * z + matrix[14];
                data[o + 3] = Float.intBitsToFloat(argb);
                vertices++;
            }
        }
    }

    void addVertices(float[] matrix, float[] xyz, int[] argb, int count) {
        for (int q = 0; q + 4 <= count; q += 4) {
            if (vertices + 4 > MAX_VERTICES) return;
            ensure(4);
            for (int v = 0; v < 4; v++) {
                int i = q + v;
                float x = xyz[i * 3];
                float y = xyz[i * 3 + 1];
                float z = xyz[i * 3 + 2];
                int o = vertices * STRIDE;
                data[o] = matrix[0] * x + matrix[4] * y + matrix[8] * z + matrix[12];
                data[o + 1] = matrix[1] * x + matrix[5] * y + matrix[9] * z + matrix[13];
                data[o + 2] = matrix[2] * x + matrix[6] * y + matrix[10] * z + matrix[14];
                data[o + 3] = Float.intBitsToFloat(argb[i]);
                vertices++;
            }
        }
    }

    private void ensure(int more) {
        int needed = (vertices + more) * STRIDE;
        if (needed > data.length) data = java.util.Arrays.copyOf(data, Math.max(needed, data.length * 2));
    }

    static int scale(int argb, float k) {
        return (argb & 0xFF000000) | channel(argb >> 16, k) << 16 | channel(argb >> 8, k) << 8 | channel(argb, k);
    }

    private static int channel(int bits, float k) {
        return Math.max(0, Math.min(255, Math.round((bits & 0xFF) * k)));
    }
}
