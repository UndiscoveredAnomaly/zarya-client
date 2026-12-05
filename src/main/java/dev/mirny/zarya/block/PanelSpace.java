package dev.mirny.zarya.block;

import dev.mirny.zarya.panel.Deck;

public final class PanelSpace {
    private PanelSpace() {
    }

    public static double[] toPanel(int turns, int col, double lx, double ly, double lz) {
        return toPanel(turns, col, Deck.BLOCKS, lx, ly, lz);
    }

    public static double[] toPanel(int turns, int col, int width, double lx, double ly, double lz) {
        double rx = lx - 8;
        double rz = lz - 8;
        double mx;
        double mz;
        switch (turns & 3) {
            case 1 -> {
                mx = rz;
                mz = -rx;
            }
            case 2 -> {
                mx = -rx;
                mz = -rz;
            }
            case 3 -> {
                mx = -rz;
                mz = rx;
            }
            default -> {
                mx = rx;
                mz = rz;
            }
        }
        return new double[]{16 * (width - 1) - 16 * col + 8 + mx, ly, 8 + mz};
    }

    public static double[] deckPoint(double[] eye, double[] hit) {
        return deckPoint(eye, hit, Deck.Y0, Deck.WIDTH);
    }

    public static double[] deckPoint(double[] eye, double[] hit, double y0, double width) {
        double dx = hit[0] - eye[0];
        double dy = hit[1] - eye[1];
        double dz = hit[2] - eye[2];
        double denominator = dy * Deck.COS - dz * Deck.SIN;
        if (Math.abs(denominator) < 1e-9) return null;
        double t = ((y0 - eye[1]) * Deck.COS + eye[2] * Deck.SIN) / denominator;
        double x = eye[0] + dx * t;
        double y = eye[1] + dy * t;
        double z = eye[2] + dz * t;
        return new double[]{width - x, (y - y0) * Deck.SIN + z * Deck.COS};
    }
}
