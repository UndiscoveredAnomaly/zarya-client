package dev.mirny.zarya.common;

public final class SynthNet {
    public static final int SIDE = 3;
    public static final int FACES = 6;
    public static final int CELLS = FACES * SIDE * SIDE;
    public static final int WIDTH = 4 * SIDE;
    public static final int HEIGHT = 3 * SIDE;
    public static final long ALL = (1L << CELLS) - 1;

    private static final int[][] FACE_AT = {{1, 1}, {2, 1}, {3, 1}, {0, 1}, {1, 0}, {1, 2}};
    private static final int[][] GRID = new int[WIDTH][HEIGHT];

    static {
        for (int[] column : GRID) java.util.Arrays.fill(column, -1);
        for (int i = 0; i < CELLS; i++) GRID[x(i)][y(i)] = i;
    }

    private SynthNet() {
    }

    public static int face(int cell) {
        return cell / (SIDE * SIDE);
    }

    public static int x(int cell) {
        return FACE_AT[face(cell)][0] * SIDE + cell % SIDE;
    }

    public static int y(int cell) {
        return FACE_AT[face(cell)][1] * SIDE + (cell % (SIDE * SIDE)) / SIDE;
    }

    public static int at(int x, int y) {
        if (x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT) return -1;
        return GRID[x][y];
    }

    public static int move(int cell, int dx, int dy) {
        int x = x(cell);
        int y = y(cell);
        for (int step = 1; step <= WIDTH; step++) {
            int found = at(x + dx * step, y + dy * step);
            if (found >= 0) return found;
        }
        return cell;
    }

    public static int[] neighbours(int cell) {
        int x = x(cell);
        int y = y(cell);
        int[] out = new int[4];
        int n = 0;
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] s : d) {
            int found = at(x + s[0], y + s[1]);
            if (found >= 0) out[n++] = found;
        }
        return java.util.Arrays.copyOf(out, n);
    }

    public static boolean has(long bits, int cell) {
        return (bits >>> cell & 1L) != 0;
    }

    public static int count(long bits) {
        return Long.bitCount(bits & ALL);
    }
}
