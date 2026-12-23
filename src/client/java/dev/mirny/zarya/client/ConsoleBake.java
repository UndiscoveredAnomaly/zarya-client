package dev.mirny.zarya.client;

import java.util.ArrayList;
import java.util.List;

final class ConsoleBake {
    private ConsoleBake() {
    }

    static List<MachineBake.Piece> cell(float[][] perTexture, int width, int height, int col, int row) {
        List<MachineBake.Piece> out = new ArrayList<>();
        for (int t = 0; t < perTexture.length; t++) {
            float[] data = perTexture[t];
            for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
                if (along(data, q, 0, width) == width - 1 - col && along(data, q, 1, height) == row) {
                    out.add(new MachineBake.Piece(t, data, q));
                }
            }
        }
        return out;
    }

    private static int along(float[] data, int q, int axis, int blocks) {
        float centre = 0;
        for (int v = 0; v < 4; v++) centre += data[q + v * 5 + axis] / 4F;
        return Math.max(0, Math.min(blocks - 1, (int) Math.floor((centre - data[q + 20 + axis] * 0.02F) / 16F)));
    }
}
