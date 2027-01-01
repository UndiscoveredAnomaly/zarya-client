package dev.mirny.zarya.block;

import dev.mirny.zarya.common.AuthAction;

public final class AuthScreenLayout {
    public static final int W = 140;
    public static final int H = 150;
    public static final double X0 = 7.55;
    public static final double X1 = 12.2;
    public static final double Y0 = 5.5;
    public static final double Y1 = 10.5;
    public static final int ROW_X = 4;
    public static final int ROW_Y = 20;
    public static final int ROW_W = 132;
    public static final int ROW_H = 26;
    public static final int ROW_STEP = 29;

    private AuthScreenLayout() {
    }

    public static boolean onScreen(double mx, double my) {
        return mx >= X0 && mx <= X1 && my >= Y0 && my <= Y1;
    }

    public static AuthAction actionAt(double mx, double my) {
        if (!onScreen(mx, my)) return null;
        double x = (X1 - mx) / (X1 - X0) * W;
        double y = (Y1 - my) / (Y1 - Y0) * H;
        if (x < ROW_X || x > ROW_X + ROW_W) return null;
        for (AuthAction a : AuthAction.values()) {
            double top = ROW_Y + a.ordinal() * ROW_STEP;
            if (y >= top && y <= top + ROW_H) return a;
        }
        return null;
    }
}
