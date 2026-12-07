package dev.mirny.zarya.block;

public final class ShopTerminalButtons {
    public static final int UP = 0;
    public static final int DOWN = 1;
    public static final int BUY = 2;
    private static final double THIRD = 1.0 / 3.0;

    private ShopTerminalButtons() {
    }

    public static int button(int rightX, int rightZ, double dx, double dz) {
        double along = (dx - 0.5) * rightX + (dz - 0.5) * rightZ;
        if (along < -THIRD / 2) return UP;
        if (along < THIRD / 2) return DOWN;
        return BUY;
    }
}
