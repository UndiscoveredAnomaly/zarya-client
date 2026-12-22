package dev.mirny.zarya.common.chat;

public final class ChatPrefix {
    public record Parsed(ChatCategory category, RadioChannel channel, String text) {
    }

    private ChatPrefix() {
    }

    public static Parsed parse(String raw) {
        if (raw == null || raw.isEmpty()) return new Parsed(ChatCategory.SAY, null, "");
        switch (raw.charAt(0)) {
            case '#':
                return new Parsed(ChatCategory.WHISPER, null, rest(raw, 1));
            case '(':
                return new Parsed(ChatCategory.LOOC, null, rest(raw, 1));
            case '[':
                return new Parsed(ChatCategory.OOC, null, rest(raw, 1));
            case '{':
                return new Parsed(ChatCategory.STAFF, null, rest(raw, 1));
            case '*':
            case '@':
                return new Parsed(ChatCategory.EMOTE, null, rest(raw, 1));
            case ';':
                return new Parsed(ChatCategory.RADIO, RadioChannel.COMMON, rest(raw, 1));
            case ':':
                if (raw.length() >= 2 && (raw.length() == 2 || Character.isWhitespace(raw.charAt(2)))) {
                    RadioChannel channel = RadioChannel.byLetter(raw.charAt(1));
                    if (channel != null) return new Parsed(ChatCategory.RADIO, channel, rest(raw, 2));
                }
                return new Parsed(ChatCategory.SAY, null, raw);
            default:
                return new Parsed(ChatCategory.SAY, null, raw);
        }
    }

    private static String rest(String raw, int from) {
        return raw.substring(from).stripLeading();
    }
}
