package dev.mirny.zarya.client.monitor;

final class Fastfetch {
    private static final int LOGO_COLUMNS = 42;
    private static final float MIN_SCALE = 0.32F;

    private Fastfetch() {
    }

    static float draw(Canvas c, float x, float y, float width, float maxScale) {
        String[] lines = TerminalLog.header();
        float scale = fit(lines, width, maxScale);
        for (int row = 0; row < lines.length; row++) {
            String line = lines[row];
            String logo = line.length() > LOGO_COLUMNS ? line.substring(0, LOGO_COLUMNS) : line;
            String right = line.length() > LOGO_COLUMNS ? line.substring(LOGO_COLUMNS) : "";
            float ly = TerminalText.line(row, y, scale);
            logo(c, logo, x, ly, scale, row);
            right(c, right, TerminalText.column(LOGO_COLUMNS, x, scale), ly, scale);
        }
        return lines.length * TerminalText.LINE * scale;
    }

    static float drawCompact(Canvas c, float x, float y, float width, float maxScale) {
        String[] lines = {"datum@DATUM-0007", "OS: ntOS v2.63 RV64IMA", "CPU: Atmosia Tritium X4 @ 2556.56 GHz"};
        float scale = fit(lines, width, maxScale);
        for (int row = 0; row < lines.length; row++) {
            titleOrText(c, lines[row], x, TerminalText.line(row, y, scale), scale);
        }
        return lines.length * TerminalText.LINE * scale;
    }

    private static float fit(String[] lines, float width, float maxScale) {
        float scale = maxScale;
        for (String line : lines) {
            float need = width / Math.max(1, line.length() * TerminalText.CELL);
            scale = Math.min(scale, need);
        }
        return Math.max(MIN_SCALE, scale);
    }

    private static void logo(Canvas c, String text, float x, float y, float scale, int row) {
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == ' ') {
                i++;
                continue;
            }
            int colour = TerminalText.logo(text.charAt(i), row);
            int end = i + 1;
            while (end < text.length() && text.charAt(end) != ' ' && TerminalText.logo(text.charAt(end), row) == colour) {
                end++;
            }
            c.text(text.substring(i, end), TerminalText.column(i, x, scale), y, scale, colour);
            i = end;
        }
    }

    private static void right(Canvas c, String text, float x, float y, float scale) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return;
        if (trimmed.chars().allMatch(ch -> ch == '-')) {
            c.text(trimmed, x, y, scale, TerminalText.COMMENT);
            return;
        }
        if (trimmed.startsWith("datum@")) {
            int at = trimmed.indexOf('@');
            c.text(trimmed.substring(0, at), x, y, scale, TerminalText.PROMPT);
            c.text(trimmed.substring(at), TerminalText.column(at, x, scale), y, scale, TerminalText.WHITE);
            return;
        }
        int colon = trimmed.indexOf(':');
        if (colon < 0) {
            c.text(trimmed, x, y, scale, TerminalText.TEXT);
            return;
        }
        c.text(trimmed.substring(0, colon + 1), x, y, scale, TerminalText.LABEL);
        c.text(trimmed.substring(colon + 1), TerminalText.column(colon + 1, x, scale), y, scale, TerminalText.TEXT);
    }

    private static void titleOrText(Canvas c, String text, float x, float y, float scale) {
        if (text.startsWith("datum@")) {
            int at = text.indexOf('@');
            c.text(text.substring(0, at), x, y, scale, TerminalText.PROMPT);
            c.text(text.substring(at), TerminalText.column(at, x, scale), y, scale, TerminalText.WHITE);
            return;
        }
        int colon = text.indexOf(':');
        if (colon < 0) {
            c.text(text, x, y, scale, TerminalText.TEXT);
            return;
        }
        c.text(text.substring(0, colon + 1), x, y, scale, TerminalText.LABEL);
        c.text(text.substring(colon + 1), TerminalText.column(colon + 1, x, scale), y, scale, TerminalText.TEXT);
    }
}
