package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.client.monitor.MonitorBoot.Line;
import java.util.ArrayList;
import java.util.List;

public final class AlphaBoot {
    private static final int BLACK = 0xFF010305;
    private static final int TEXT = 0xFF9BE8B6;
    private static final int OK = 0xFF5CE08A;
    private static final int WARN = 0xFFFFB347;
    private static final int BAD = 0xFFFF5A4D;
    private static final int HEAD = 0xFFE8EEF4;

    private static final int FULL_FROM = 37;
    private static final int NARROW_FROM = 19;

    private static final double[] AT = {0.7, 1.0, 1.5, 1.8, 2.1, 2.6, 3.8, 4.5, 5.1, 5.6, 6.3, 6.9};

    static final List<Line> LINES = log(
            "DATUM CONTROL ROOM TERMINAL  v4.2.1", null,
            "UNEXPECTED SHUTDOWN. COLD START", "FAULT",
            "DISPLAY BACKLIGHT ARRAY", "OK",
            "FRAME BUFFER ALLOCATION", "OK",
            "PANEL BUS HANDSHAKE", "OK",
            "REQUESTING LINK TO DATUM MAINFRAME", null,
            "MAINFRAME LINK", "OVERRIDDEN",
            "PRIORITY SOURCE: SELF-DESTRUCT DEVICE", null,
            "NUCLEAR AUTHENTICATION DISK", "VERIFIED",
            "NUCLEAR AUTHORIZATION CODE", "ACCEPTED",
            "WARHEAD", "ARMED",
            "DETONATION SEQUENCE", "START");

    static final List<Line> NARROW = log(
            "DATUM TERMINAL", null,
            "COLD START", "FAULT",
            "BACKLIGHT", "OK",
            "FRAME BUFFER", "OK",
            "PANEL BUS", "OK",
            "LINK REQUEST", null,
            "MAINFRAME", "OVERRIDE",
            "PRIORITY: NUKE", null,
            "AUTH DISK", "VERIFIED",
            "AUTH CODE", "ACCEPTED",
            "WARHEAD", "ARMED",
            "DETONATION", "START");

    static final List<Line> TINY = log(
            "DATUM v4.2.1", null,
            "COLD BOOT", "FAIL",
            "BACKLIGHT", "OK",
            "FRAMEBUF", "OK",
            "PANEL BUS", "OK",
            "LINK REQ", null,
            "LINK", "OVRD",
            "SRC: NUKE", null,
            "AUTH DISK", "OK",
            "AUTH CODE", "OK",
            "WARHEAD", "ARMED",
            "DETONATE", "START");

    private AlphaBoot() {
    }

    private static List<Line> log(String... pairs) {
        List<Line> out = new ArrayList<>();
        for (int i = 0; i < pairs.length; i += 2) {
            String text = pairs[i];
            String status = pairs[i + 1];
            boolean bad = status != null && !status.equals("OK") && !status.equals("VERIFIED") && !status.equals("ACCEPTED");
            int color = i == 0 ? HEAD : i == 14 ? WARN : TEXT;
            out.add(new Line(text, status, color, bad ? BAD : OK));
        }
        return List.copyOf(out);
    }

    public static void draw(Canvas c, float w, float h, double age) {
        if (age < AT[0]) {
            c.layer(0);
            c.rect(0, 0, w, h, BLACK);
            return;
        }
        float room = MonitorBoot.charsAcross((int) w, (int) h);
        List<Line> log = room >= FULL_FROM ? LINES : room >= NARROW_FROM ? NARROW : TINY;
        MonitorBoot.drawTimed(c, log, i -> (float) AT[i], (float) age, (int) w, (int) h);
    }
}
