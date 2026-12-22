package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MachineShape;
import java.util.ArrayList;
import java.util.List;

final class MachineBake {
    private MachineBake() {
    }

    record Piece(int texture, float[] data, int from) {
    }

    static List<List<Piece>> bin(float[][] perTexture, MachineShape shape) {
        List<List<Piece>> cells = new ArrayList<>(shape.size());
        for (int n = 0; n < shape.size(); n++) cells.add(new ArrayList<>());
        for (int t = 0; t < perTexture.length; t++) {
            float[] data = perTexture[t];
            for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
                cells.get(cellOf(data, q, shape)).add(new Piece(t, data, q));
            }
        }
        return cells;
    }

    static int cellOf(float[] data, int q, MachineShape shape) {
        float[] centre = new float[3];
        for (int v = 0; v < 4; v++) {
            for (int a = 0; a < 3; a++) centre[a] += data[q + v * 5 + a] / 4F;
        }
        int[] c = new int[3];
        int[] size = {shape.width, shape.height, shape.depth};
        for (int a = 0; a < 3; a++) {
            c[a] = Math.max(0, Math.min(size[a] - 1, (int) Math.floor((centre[a] - data[q + 20 + a] * 0.02F) / 16F)));
        }
        int cell = shape.index(c[0], c[1], c[2]);
        if (shape.box(cell) != null) return cell;
        int best = shape.anchor();
        int nearest = Integer.MAX_VALUE;
        for (int n = 0; n < shape.size(); n++) {
            if (shape.box(n) == null) continue;
            int d = Math.abs(shape.i(n) - c[0]) + Math.abs(shape.j(n) - c[1]) + Math.abs(shape.k(n) - c[2]);
            if (d < nearest) {
                nearest = d;
                best = n;
            }
        }
        return best;
    }

    static List<RackBake.Quad> quads(List<Piece> pieces, int cellI, int cellJ, int cellK, int turns) {
        int cos = new int[]{1, 0, -1, 0}[turns & 3];
        int sin = new int[]{0, 1, 0, -1}[turns & 3];
        List<RackBake.Quad> out = new ArrayList<>(pieces.size());
        float[] x = new float[4];
        float[] y = new float[4];
        float[] z = new float[4];
        for (Piece piece : pieces) {
            float[] data = piece.data();
            int q = piece.from();
            for (int v = 0; v < 4; v++) {
                int i = q + v * 5;
                float dx = data[i] / 16F - cellI - 0.5F;
                float dz = data[i + 2] / 16F - cellK - 0.5F;
                x[v] = 0.5F + dx * cos + dz * sin;
                z[v] = 0.5F - dx * sin + dz * cos;
                y[v] = data[i + 1] / 16F - cellJ;
            }
            float nx = data[q + 20] * cos + data[q + 22] * sin;
            float nz = -data[q + 20] * sin + data[q + 22] * cos;
            float ny = data[q + 21];
            RackBake.Quad quad = new RackBake.Quad(RackBake.nearestFace(nx, ny, nz), piece.texture());
            quad.normal[0] = nx;
            quad.normal[1] = ny;
            quad.normal[2] = nz;
            boolean flip = RackBake.windingAgainst(x, y, z, nx, ny, nz);
            for (int k = 0; k < 4; k++) {
                int v = flip ? (4 - k) % 4 : k;
                int i = q + v * 5;
                quad.xyz[k * 3] = x[v];
                quad.xyz[k * 3 + 1] = y[v];
                quad.xyz[k * 3 + 2] = z[v];
                quad.uv[k * 2] = data[i + 3];
                quad.uv[k * 2 + 1] = data[i + 4];
            }
            out.add(quad);
        }
        return out;
    }
}
