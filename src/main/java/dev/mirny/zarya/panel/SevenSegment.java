package dev.mirny.zarya.panel;

public final class SevenSegment {
    public static final int CELLS = 8;
    private static final float STEP = 0.73F, WIDE = 0.55F, SLIM = 0.28F, THICK = 0.105F, GAP = 0.012F;
    private static final String KEYS = "0123456789- INFTYER";
    private static final String[] LIT = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg", "g", "", "bc", "ceg", "aefg", "defg", "bcdfg", "adefg", "eg"};

    private SevenSegment() {
    }

    public static boolean has(char c) {
        return c == '.' || KEYS.indexOf(c) >= 0;
    }

    public static void draw(LitShape.Sink to, String text, float right, float b, float size, float h) {
        int cells = 0;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) != '.') cells++;
        float squeeze = cells > CELLS ? (float) CELLS / cells : 1;
        float x = right;
        float half = size / 2;
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '.') {
                float s = THICK * size;
                float l = x + (STEP - WIDE) * size * squeeze / 2 - s / 2;
                flat(to, l, b - half, l + s, b - half + s, h);
                continue;
            }
            int key = KEYS.indexOf(c);
            String lit = key < 0 ? "g" : LIT[key];
            float l = x - WIDE * size * squeeze, t = THICK * size, e = t / 2;
            float left = l + e, side = x - e, top = b + half - e, low = b - half + e;
            for (int k = 0; k < lit.length(); k++) {
                switch (lit.charAt(k)) {
                    case 'a' -> across(to, left, side, top, e, h, size);
                    case 'g' -> across(to, left, side, b, e, h, size);
                    case 'd' -> across(to, left, side, low, e, h, size);
                    case 'f' -> up(to, left, b, top, e, h, size);
                    case 'b' -> up(to, side, b, top, e, h, size);
                    case 'e' -> up(to, left, low, b, e, h, size);
                    default -> up(to, side, low, b, e, h, size);
                }
            }
            x -= (c == 'I' ? SLIM : STEP) * size * squeeze;
        }
    }

    private static void across(LitShape.Sink to, float l, float r, float y, float e, float h, float size) {
        float g = GAP * size;
        l += g;
        r -= g;
        point(to, l, y, h);
        point(to, l + e, y - e, h);
        point(to, r - e, y - e, h);
        point(to, r, y, h);
        point(to, l, y, h);
        point(to, r, y, h);
        point(to, r - e, y + e, h);
        point(to, l + e, y + e, h);
    }

    private static void up(LitShape.Sink to, float x, float d, float u, float e, float h, float size) {
        float g = GAP * size;
        d += g;
        u -= g;
        point(to, x, d, h);
        point(to, x + e, d + e, h);
        point(to, x + e, u - e, h);
        point(to, x, u, h);
        point(to, x, d, h);
        point(to, x, u, h);
        point(to, x - e, u - e, h);
        point(to, x - e, d + e, h);
    }

    private static void flat(LitShape.Sink to, float l, float d, float r, float u, float h) {
        point(to, l, d, h);
        point(to, r, d, h);
        point(to, r, u, h);
        point(to, l, u, h);
    }

    private static void point(LitShape.Sink to, float a, float b, float h) {
        to.point(a, b, h, 1);
    }
}
