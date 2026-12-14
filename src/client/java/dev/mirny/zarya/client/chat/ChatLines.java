package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.RadioChannel;

public final class ChatLines {
    private ChatLines() {
    }

    public static ChatEntry entry(int category, int channel, String speaker, String tag, String text, boolean loud, String time, long now) {
        ChatCategory[] categories = ChatCategory.values();
        ChatCategory kind = category >= 0 && category < categories.length ? categories[category] : ChatCategory.SYSTEM;
        RadioChannel[] channels = RadioChannel.values();
        RadioChannel radio = channel >= 0 && channel < channels.length ? channels[channel] : null;
        if (kind == ChatCategory.RADIO && radio == null) kind = ChatCategory.SAY;
        return new ChatEntry(kind, kind == ChatCategory.RADIO ? radio : null, speaker, tag.isEmpty() ? null : tag, text, loud, time, now);
    }

    public static void receive(int category, int channel, String speaker, String tag, String text, boolean loud) {
        ChatLog.add(entry(category, channel, speaker, tag, text, loud, ChatClock.label(), System.currentTimeMillis()));
    }
}
