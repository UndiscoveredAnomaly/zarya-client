package dev.mirny.zarya.client.chat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatClassifier {
    private static final Pattern ANNOUNCEMENT = Pattern.compile("^\\[([^\\[\\]|]+?) \\| ([^\\[\\]]+?)\\] > (.*)$", Pattern.DOTALL);

    private ChatClassifier() {
    }

    public static ChatEntry systemMessage(net.minecraft.network.chat.Component message, String time, long now) {
        ChatEntry entry = system(message.getString(), time, now);
        return ChatEntry.withRich(entry, message);
    }

    public static ChatEntry system(String text, String time, long now) {
        Matcher m = ANNOUNCEMENT.matcher(text);
        if (m.matches()) {
            String level = m.group(2).trim();
            return ChatEntry.datum(m.group(1).trim() + " | " + level.toUpperCase(java.util.Locale.ROOT), m.group(3),
                    level.equalsIgnoreCase("CRITICAL"), time, now);
        }
        return ChatEntry.system(text, time, now);
    }

    public static boolean joinOrLeave(String translationKey) {
        return translationKey != null && translationKey.startsWith("multiplayer.player.")
                && (translationKey.contains(".joined") || translationKey.contains(".left"));
    }
}
