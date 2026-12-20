package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.RadioChannel;
import net.minecraft.network.chat.Component;

public record ChatEntry(ChatCategory category, RadioChannel channel, String speaker, String tag, String text,
                        boolean loud, String time, long arrivedMillis, Component rich) {
    public ChatEntry(ChatCategory category, RadioChannel channel, String speaker, String tag, String text,
                     boolean loud, String time, long arrivedMillis) {
        this(category, channel, speaker, tag, text, loud, time, arrivedMillis, null);
    }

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

    public static ChatEntry richSystem(Component message, String time, long now) {
        return new ChatEntry(ChatCategory.SYSTEM, null, "", null, message.getString(), false, time, now, message);
    }

    public static ChatEntry withRich(ChatEntry entry, Component rich) {
        return new ChatEntry(entry.category(), entry.channel(), entry.speaker(), entry.tag(), entry.text(), entry.loud(),
                entry.time(), entry.arrivedMillis(), rich);
    }
}
