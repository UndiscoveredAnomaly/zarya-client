package dev.mirny.zarya.common;

public final class CyclotronParts {
    public enum Kind {
        PIPE("pipe", "Cyclotron pipe", 4, 3, 1, 1),
        JUNCTION("junction", "Junction box", 3, 1, 1, 1),
        CABLES("cables", "Cable run", 3, 1, 1, 1),
        RF_DRIVE("rf_drive", "RF drive", 1, 3, 3, 2);

        public final String id;
        public final String display;
        public final int count;
        public final int sx;
        public final int sy;
        public final int sz;

        Kind(String id, String display, int count, int sx, int sy, int sz) {
            this.id = id;
            this.display = display;
            this.count = count;
            this.sx = sx;
            this.sy = sy;
            this.sz = sz;
        }

        public int cells() {
            return sx * sy * sz;
        }

        public int masterPart() {
            return (sx - 1) / 2;
        }

        public int partX(int part) {
            return part % sx;
        }

        public int partY(int part) {
            return part / sx % sy;
        }

        public int partZ(int part) {
            return part / (sx * sy);
        }

        public int offset() {
            int o = 0;
            for (Kind k : values()) {
                if (k == this) return o;
                o += k.count;
            }
            return o;
        }
    }

    public static final double GEIGER_FULL = 30;
    public static final double BLAST_AT = 30;
    public static final int TOTAL;
    public static final int ALL;
    public static final int RF_BIT;

    static {
        int n = 0;
        for (Kind k : Kind.values()) n += k.count;
        TOTAL = n;
        ALL = (1 << n) - 1;
        RF_BIT = 1 << Kind.RF_DRIVE.offset();
    }

    private CyclotronParts() {
    }

    public static int bit(Kind kind, int index) {
        return 1 << (kind.offset() + index);
    }

    public static boolean valid(Kind kind, int index) {
        return index >= 0 && index < kind.count;
    }

    public static int remaining(int mask) {
        return Integer.bitCount(mask & ALL);
    }
}
