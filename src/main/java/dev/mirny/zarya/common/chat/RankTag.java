package dev.mirny.zarya.common.chat;

public final class RankTag {
    public record Decoded(String text, int color) {
    }

    private RankTag() {
    }

    public static String encode(String text, int color) {
        if (text == null || text.isBlank()) return "";
        return String.format("#%06X %s", color & 0xFFFFFF, text.trim());
    }

    public static Decoded decode(String tag) {
        if (tag == null || tag.length() < 9 || tag.charAt(0) != '#' || tag.charAt(7) != ' ') return null;
        try {
            int color = Integer.parseInt(tag.substring(1, 7), 16);
            String text = tag.substring(8).trim();
            return text.isEmpty() ? null : new Decoded(text, color);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
