package dev.mirny.zarya.block;

public enum MiniMonitorSize {
    W3H2(3, 2),
    W3H1(3, 1),
    W1H2(1, 2),
    W2H1(2, 1);

    public static final int MAX_COLS = 3;
    public static final int MAX_ROWS = 2;

    private final int cols;
    private final int rows;

    MiniMonitorSize(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
    }

    public int cols() {
        return cols;
    }

    public int rows() {
        return rows;
    }

    public String label() {
        return cols + "x" + rows;
    }
}
