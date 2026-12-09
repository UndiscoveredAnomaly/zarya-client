package dev.mirny.zarya.common;

public enum CellType {
    STABLE("Stable", 0x5AFF78),
    NORMAL("Normal", 0xFFEB46),
    REACTIVE("Reactive", 0xBE6EFF),
    REPROCESSED("Reprocessed", 0x96795F),
    BUFFERED("Buffered", 0x3CDCC8),
    SPLIT("Split", 0xEBEBF0),
    OVERDRIVE("Overdrive", 0xFF8C28),
    CRITICAL("Critical", 0xFF3C37);

    public static final int BASE = 3;

    public final String display;
    public final int rgb;

    CellType(String display, int rgb) {
        this.display = display;
        this.rgb = rgb;
    }

    public boolean base() {
        return ordinal() < BASE;
    }

    public boolean mixed() {
        return ordinal() >= BASE;
    }
}
