package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.AuthAction;

import static dev.mirny.zarya.block.AuthScreenLayout.*;

public final class AuthScreen {
    static final int BACK = 0xFF04140A;
    static final int GREEN = 0xFF5BE38A;
    static final int DIM = 0xFF2C7D4A;
    static final int FAINT = 0xFF143D24;
    static final int BRIGHT = 0xFFD9FFE6;
    static final int BAD_BACK = 0xFF4A1710;
    static final int BAD = 0xFFFFB6AA;

    public record View(boolean card, String name, AuthAction request, boolean sender, float left, float window, String title, String line, boolean bad, boolean protection) {
    }

    private AuthScreen() {
    }

    public static void draw(Canvas c, View v) {
        c.rect(0, 0, W, H, BACK);
        String foot = v.card ? v.name : "READY";
        if (!v.title.isEmpty()) {
            head(c, v.bad && !v.title.equals("PROTECTION") ? "DENIED" : "CONFIRMED", v.bad ? BAD : BRIGHT);
            big(c, v.title, v.line, v.bad ? BAD : BRIGHT, v.bad ? BAD : GREEN);
        } else if (v.sender && v.request != null) {
            head(c, "WAITING", BRIGHT);
            big(c, v.request.label, "SECOND DEVICE", BRIGHT, GREEN);
            frame(c, 12, 96, 116, 14, FAINT);
            c.rect(13, 97, 114 * Math.max(0, Math.min(1, v.left / v.window)), 12, GREEN);
            centre(c, String.format(java.util.Locale.ROOT, "%.1f S", Math.max(0, v.left)), 116, 9, BRIGHT);
        } else {
            head(c, v.request != null ? v.request.label + " REQUESTED" : v.card ? "SELECT ACTION" : "AUTHENTICATION", BRIGHT);
            if (v.card) menu(c, v);
            else big(c, "INSERT ID", "ADMIN ACCESS", BRIGHT, GREEN);
        }
        c.rect(2, 137, 136, 1, DIM);
        text(c, foot, 4, 140, 8, 132, DIM);
    }

    private static void head(Canvas c, String s, int colour) {
        text(c, s, 4, 5, 8, 132, colour);
        c.rect(2, 16, 136, 1, DIM);
    }

    private static void menu(Canvas c, View v) {
        for (AuthAction a : AuthAction.values()) {
            float y = ROW_Y + a.ordinal() * ROW_STEP;
            boolean on = v.request == a;
            boolean off = a == AuthAction.PROTECTION && !v.protection;
            c.rect(ROW_X, y, ROW_W, ROW_H, on ? GREEN : off ? BAD_BACK : BACK);
            frame(c, ROW_X, y, ROW_W, ROW_H, on ? GREEN : off ? BAD : DIM);
            int ink = on ? BACK : off ? BAD : BRIGHT;
            float x = ROW_X + 8;
            if (a.code != null) {
                c.rect(x, y + 8, 10, 10, a.code == AlertCode.EPSILON ? 0xFF0A0A0A : 0xFF000000 | a.code.rgb());
                frame(c, x, y + 8, 10, 10, on ? BACK : DIM);
                x += 17;
            }
            text(c, a.label, x, y + 9, 9, 84, ink);
            if (a.code == null) {
                String s = off ? "OFF" : "ON";
                text(c, s, ROW_X + ROW_W - 8 - c.textWidth(s, 9 / 8F), y + 9, 9, 40, ink);
            }
        }
    }

    private static void big(Canvas c, String a, String b, int first, int second) {
        centre(c, a, 50, a.length() > 10 ? 15 : 17, first);
        centre(c, b, 74, 10, second);
    }

    private static void centre(Canvas c, String s, float y, float px, int colour) {
        float k = Math.min(px / 8F, (W - 10) / Math.max(1, c.textWidth(s, 1)));
        c.text(s, W / 2F - c.textWidth(s, k) / 2, y, k, colour);
    }

    private static void text(Canvas c, String s, float x, float y, float px, float room, int colour) {
        float k = Math.min(px / 8F, room / Math.max(1, c.textWidth(s, 1)));
        c.text(s, x, y, k, colour);
    }

    private static void frame(Canvas c, float x, float y, float w, float h, int colour) {
        c.rect(x, y, w, 1, colour);
        c.rect(x, y + h - 1, w, 1, colour);
        c.rect(x, y + 1, 1, h - 2, colour);
        c.rect(x + w - 1, y + 1, 1, h - 2, colour);
    }
}
