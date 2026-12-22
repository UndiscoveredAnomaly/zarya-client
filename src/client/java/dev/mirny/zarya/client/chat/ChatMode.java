package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.ChatPrefix;
import java.util.Locale;

public final class ChatMode {
    public static final int SPEECH_COLOUR = 0xF0C94E;
    public static final int COMMAND_COLOUR = 0x9FC4E8;

    public record Label(String text, int colour) {
    }

    private ChatMode() {
    }

    public static Label of(String typed) {
        if (typed.startsWith("/")) return new Label("COMMAND", COMMAND_COLOUR);
        ChatPrefix.Parsed parsed = ChatPrefix.parse(typed);
        ChatCategory category = parsed.category();
        return switch (category) {
            case RADIO -> new Label(parsed.channel().label().toUpperCase(Locale.ROOT), ChatLook.channelColour(parsed.channel()));
            case LOOC -> new Label(ChatLook.label(category), ChatLook.LOOC_COLOUR);
            case OOC -> new Label(ChatLook.label(category), ChatLook.OUT_OF_CHARACTER);
            case STAFF -> new Label("STAFF", ChatLook.STAFF);
            case WHISPER -> new Label("WHISPER", ChatLook.WHISPER);
            case EMOTE -> new Label("EMOTE", SPEECH_COLOUR);
            default -> new Label("SAY", SPEECH_COLOUR);
        };
    }
}
