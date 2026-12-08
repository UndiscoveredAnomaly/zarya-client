package dev.mirny.zarya.common;

public record CyclotronView(int state, int grade, int beam, int coolant, int phase, int phases, double phaseLeft, double temp,
                            double low, double high, double stray, double requiredMw, double outputMw, double lockout,
                            String recipe, String phaseName, String failure, int cells, int mounts, double warn, double fault, int damaged) {
    public static final CyclotronView EMPTY = new CyclotronView(0, 0, 0, 2, 0, 0, 0, CyclotronRecipes.AMBIENT, 0, 0, 0, 0, 0, 0,
            "", "", "", 0, 0, 0, -1, 0);

    public static final int EMPTY_CELL = 3;

    public static int pack(int[] mounts, boolean[] locked) {
        int packed = 0;
        for (int i = 0; i < mounts.length; i++) {
            packed |= (mounts[i] + 1) << (3 * i);
            if (locked[i]) packed |= 1 << (9 + i);
        }
        return packed;
    }

    public boolean warning() {
        return warn > 0;
    }

    public boolean faulting() {
        return state == CyclotronStates.FAULT;
    }

    public boolean broken() {
        return state == CyclotronStates.BROKEN;
    }

    public boolean mountLocked(int i) {
        return ((mounts >> (9 + i)) & 1) != 0;
    }

    public int mount(int i) {
        return ((mounts >> (3 * i)) & 7) - 1;
    }

    public int lockedCount() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) >= 0 && mountLocked(i)) n++;
        return n;
    }

    public int loadedEmpty() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) == EMPTY_CELL) n++;
        return n;
    }

    public int readyCells() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) >= 0 && mount(i) != EMPTY_CELL) n++;
        return n;
    }
}
