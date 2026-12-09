package dev.mirny.zarya.block;

import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.CyclotronView;

public final class CyclotronMountLook {
    public static final float SLIDE = 3.0F;
    public static final float DOOR_LIFT = 7.6F;
    public static final float STEPS = 2;

    private CyclotronMountLook() {
    }

    public static boolean shut(CyclotronView view) {
        return view.state() != 0;
    }

    public static String cellPart(CyclotronView view, int mount) {
        int cell = view.mount(mount);
        if (cell < 0) return null;
        if (cell == CyclotronView.SPENT_CELL) return "cell_spent";
        if (cell >= CellType.values().length) return "cell_empty";
        return "cell_" + CellType.values()[cell].name().toLowerCase(java.util.Locale.ROOT);
    }

    public static float slide(float progress) {
        return clamp(progress);
    }

    public static float door(float progress) {
        return clamp(progress - 1);
    }

    private static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }
}
