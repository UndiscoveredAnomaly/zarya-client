package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.RadioChannel;

public final class ChatLook {
    public static final int CREAM = 0xF1EDE6;
    public static final int WHITE = 0xFFFFFF;
    public static final int WHISPER = 0xBDB7AC;
    public static final int LOOC_COLOUR = 0xEBC44B;
    public static final int OUT_OF_CHARACTER = 0xC8A22A;
    public static final int DATUM_TAG = 0x9FC4E8;
    public static final int SYSTEM = 0xCFCABF;
    public static final int STAFF = 0xFF2B2B;
    public static final int TIME = 0x6F6B63;

    public static final long VISIBLE_MILLIS = 15000;
    public static final long FADE_MILLIS = 2000;
    public static final float LOUD_SCALE = 1.5F;

    private ChatLook() {
    }

    public static int channelColour(RadioChannel channel) {
        return switch (channel) {
            case COMMON -> 0x35D84A;
            case COMMAND -> 0xF0C94E;
            case ENGINEERING -> 0xF09A5E;
            case REACTOR_OPS -> 0x7FA6EE;
            case REQUISITIONS -> 0xD4B17F;
            case MEDICAL -> 0x6FD2DC;
            case CENTRAL_COMMAND -> 0x2681A5;
            case SYNDICATE -> 0xC23A35;
            case SERVICE -> 0x9BD67A;
            case SCIENCE -> 0xC39BE6;
            case SECURITY -> 0xFF6B63;
        };
    }

    public static int bodyColour(ChatEntry entry) {
        return switch (entry.category()) {
            case RADIO -> channelColour(entry.channel());
            case WHISPER -> WHISPER;
            case LOOC -> LOOC_COLOUR;
            case OOC -> OUT_OF_CHARACTER;
            case DATUM -> WHITE;
            case SYSTEM -> SYSTEM;
            case STAFF -> STAFF;
            case SAY, EMOTE -> CREAM;
        };
    }

    public static float lifeAlpha(long ageMillis) {
        return lifeAlpha(ageMillis, VISIBLE_MILLIS);
    }

    public static float lifeAlpha(long ageMillis, long visibleMillis) {
        if (ageMillis <= visibleMillis) return 1F;
        if (ageMillis >= visibleMillis + FADE_MILLIS) return 0F;
        return 1F - (ageMillis - visibleMillis) / (float) FADE_MILLIS;
    }

    public static float rankAlpha(int rankFromNewest) {
        if (rankFromNewest >= 9) return 0.5F;
        if (rankFromNewest >= 5) return 0.75F;
        return 1F;
    }

    public static String label(ChatCategory category) {
        return switch (category) {
            case LOOC -> "LOOC";
            case OOC -> "OOC";
            default -> category.name();
        };
    }
}
