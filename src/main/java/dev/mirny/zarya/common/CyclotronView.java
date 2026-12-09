package dev.mirny.zarya.common;

public record CyclotronView(int state, int grade, int beam, int coolant, int phase, int phases, double phaseLeft, double temp,
                            double low, double high, double stray, double requiredMw, double outputMw, double lockout,
                            String recipe, String phaseName, String failure, int cells, int mounts, double warn, double fault, int damaged, boolean acked,
                            boolean mix) {
    public static final CyclotronView EMPTY = new CyclotronView(0, 0, 0, 2, 0, 0, 0, CyclotronRecipes.AMBIENT, 0, 0, 0, 0, 0, 0,
            "", "", "", 0, 0, 0, -1, 0, false);

    public static final int EMPTY_CELL = CellType.values().length;
    public static final int SPENT_CELL = EMPTY_CELL + 1;
    public static final int MOUNT_BITS = 4;
    public static final int LOCK_SHIFT = 3 * MOUNT_BITS;

    public CyclotronView(int state, int grade, int beam, int coolant, int phase, int phases, double phaseLeft, double temp,
                         double low, double high, double stray, double requiredMw, double outputMw, double lockout,
                         String recipe, String phaseName, String failure, int cells, int mounts, double warn, double fault, int damaged, boolean acked) {
        this(state, grade, beam, coolant, phase, phases, phaseLeft, temp, low, high, stray, requiredMw, outputMw, lockout, recipe,
                phaseName, failure, cells, mounts, warn, fault, damaged, acked, false);
    }

    public static int pack(int[] mounts, boolean[] locked) {
        int packed = 0;
        for (int i = 0; i < mounts.length; i++) {
            packed |= (mounts[i] + 1) << (MOUNT_BITS * i);
            if (locked[i]) packed |= 1 << (LOCK_SHIFT + i);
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
        return ((mounts >> (LOCK_SHIFT + i)) & 1) != 0;
    }

    public int mount(int i) {
        return ((mounts >> (MOUNT_BITS * i)) & 15) - 1;
    }

    public int lockedCount() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) >= 0 && mountLocked(i)) n++;
        return n;
    }

    public int loaded() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) >= 0) n++;
        return n;
    }

    public int loadedEmpty() {
        int n = 0;
        for (int i = 0; i < 3; i++) if (mount(i) == EMPTY_CELL) n++;
        return n;
    }

    public int readyCells() {
        return cells;
    }
}
