package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.RadioChannel;

public record ChatEntry(ChatCategory category, RadioChannel channel, String speaker, String tag, String text,
                        boolean loud, String time, long arrivedMillis) {
    public static ChatEntry speech(ChatCategory category, String speaker, String text, String time, long now) {
        return new ChatEntry(category, null, speaker, null, text, false, time, now);
    }

    public static ChatEntry radio(RadioChannel channel, String speaker, String text, boolean loud, String time, long now) {
        return new ChatEntry(ChatCategory.RADIO, channel, speaker, null, text, loud, time, now);
    }

    public static ChatEntry datum(String tag, String text, boolean loud, String time, long now) {
        return new ChatEntry(ChatCategory.DATUM, null, "", tag, text, loud, time, now);
    }

    public static ChatEntry system(String text, String time, long now) {
        return new ChatEntry(ChatCategory.SYSTEM, null, "", null, text, false, time, now);
    }
}
