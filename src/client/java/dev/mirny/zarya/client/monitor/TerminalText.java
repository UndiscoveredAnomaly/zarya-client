package dev.mirny.zarya.client.monitor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TerminalText {
    static final int BG = 0xFF010305;
    static final int TEXT = 0xFFE6EDF3;
    static final int LABEL = 0xFF36C7F2;
    static final int PROMPT = 0xFF5CE08A;
    static final int COMMENT = 0xFF5A6675;
    static final int GREEN = 0xFF5CE08A;
    static final int AMBER = 0xFFFFC857;
    static final int RED = 0xFFFF5A4D;
    static final int BLUE = 0xFF4D8DFF;
    static final int VIOLET = 0xFF9B7BFF;
    static final int MAGENTA = 0xFFFF6BC1;
    static final int CYAN = 0xFF36C7F2;
    static final int WHITE = 0xFFE6EDF3;
    static final int LOGO_EDGE = 0xFFA8ECFF;

    static final float CELL = 6F;
    static final float LINE = 9F;

    private static final Pattern TIMESTAMP = Pattern.compile("\\d{6}\\.\\d{3}");

    private TerminalText() {
    }

    static float column(int col, float origin, float scale) {
        return origin + col * CELL * scale;
    }

    static float line(int row, float origin, float scale) {
        return origin + row * LINE * scale;
    }

    static int columns(float width, float scale) {
        return Math.max(1, (int) (width / (CELL * scale)));
    }

    static int lines(float height, float scale) {
        return Math.max(1, (int) (height / (LINE * scale)));
    }

    record Span(String text, int color, int col) {
    }

    static Span at(int col, String text, int color) {
        return new Span(text, color, col);
    }

    static Span after(String text, int color) {
        return new Span(text, color, -1);
    }

    static void row(Canvas c, float originX, float y, float scale, Span... spans) {
        float cursor = originX;
        for (Span span : spans) {
            if (span.col() >= 0) cursor = column(span.col(), originX, scale);
            c.text(span.text(), cursor, y, scale, span.color());
            cursor += span.text().length() * CELL * scale;
        }
    }

    static void rowAt(Canvas c, int row, float originX, float originY, float scale, Span... spans) {
        row(c, originX, line(row, originY, scale), scale, spans);
    }

    static String pad(String text, int width) {
        if (text.length() >= width) return text;
        return text + " ".repeat(width - text.length());
    }

    static int logo(char ch, int row) {
        return switch (ch) {
            case '+', '=', ':', '-', '.', '*' -> LOGO_EDGE;
            default -> WHITE;
        };
    }

    static void logLine(Canvas c, String text, float x, float y, float scale) {
        float cursor = x;
        int i = 0;
        if (text.startsWith("datum@")) {
            int at = text.indexOf('@');
            int colon = text.indexOf(':', at);
            int space = text.indexOf(' ', colon > 0 ? colon : at);
            if (at > 0 && colon > at) {
                cursor = draw(c, text.substring(0, at), cursor, y, scale, PROMPT);
                cursor = draw(c, text.substring(at, colon), cursor, y, scale, WHITE);
                int end = space < 0 ? text.length() : space;
                cursor = draw(c, text.substring(colon, end), cursor, y, scale, COMMENT);
                if (end < text.length()) cursor = draw(c, " ", cursor, y, scale, TEXT);
                rest(c, text.substring(Math.min(text.length(), end + 1)), cursor, y, scale);
                return;
            }
        }
        if (text.startsWith("[")) {
            int close = text.indexOf(']');
            if (close > 1) {
                String inside = text.substring(1, close).trim();
                cursor = draw(c, text.substring(0, close + 1), cursor, y, scale, tagColor(inside));
                int end = close + 1;
                while (end < text.length() && text.charAt(end) == ' ') end++;
                cursor = draw(c, text.substring(close + 1, end), cursor, y, scale, TEXT);
                rest(c, text.substring(end), cursor, y, scale);
                return;
            }
        }
        rest(c, text, cursor, y, scale);
    }

    private static int tagColor(String inside) {
        if (TIMESTAMP.matcher(inside).matches()) return COMMENT;
        return switch (inside.toLowerCase(java.util.Locale.ROOT)) {
            case "ok" -> GREEN;
            case "info" -> CYAN;
            case "warn", "warning" -> AMBER;
            case "err", "error", "fail", "failed" -> RED;
            default -> LABEL;
        };
    }

    private static void rest(Canvas c, String text, float x, float y, float scale) {
        float cursor = x;
        int i = 0;
        while (i < text.length()) {
            char ch = text.charAt(i);
            if (ch == '.') {
                int end = i;
                while (end < text.length() && text.charAt(end) == '.') end++;
                if (end - i >= 3) {
                    cursor = draw(c, text.substring(i, end), cursor, y, scale, COMMENT);
                    i = end;
                    continue;
                }
            }
            if (Character.isLetter(ch)) {
                int end = i;
                while (end < text.length() && (Character.isLetter(text.charAt(end)) || text.charAt(end) == '-')) end++;
                String word = text.substring(i, end);
                cursor = draw(c, word, cursor, y, scale, wordColor(word));
                i = end;
                continue;
            }
            int end = i + 1;
            while (end < text.length() && !Character.isLetter(text.charAt(end)) && text.charAt(end) != '.') end++;
            cursor = draw(c, text.substring(i, end), cursor, y, scale, TEXT);
            i = end;
        }
    }

    private static int wordColor(String word) {
        return switch (word.toLowerCase(java.util.Locale.ROOT)) {
            case "ok", "up", "reachable", "verified", "nominal", "complete", "completed", "running", "acquired",
                    "online", "linked", "passed", "holding" -> GREEN;
            case "fail", "failed", "err", "error", "down", "lost", "unreachable", "aborted", "timeout", "offline",
                    "degraded", "removed", "severed", "denied", "fault", "critical", "exceeded" -> RED;
            case "warn", "warning", "standby", "suspend", "retry", "pending" -> AMBER;
            default -> TEXT;
        };
    }

    private static float draw(Canvas c, String text, float x, float y, float scale, int colour) {
        c.text(text, x, y, scale, colour);
        return x + text.length() * CELL * scale;
    }
}
