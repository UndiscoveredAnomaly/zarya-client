package dev.mirny.zarya.common.chat;

public final class ChatReach {
    public static final double SAY = 10.0;
    public static final double MEGAPHONE = 30.0;
    public static final double WHISPER = 2.0;
    public static final double WHISPER_GARBLED = 3.0;

    public enum Hearing {
        FULL,
        GARBLED,
        NONE
    }

    private ChatReach() {
    }

    public static Hearing hearing(ChatCategory category, double distance) {
        return hearing(category, distance, false);
    }

    public static Hearing hearing(ChatCategory category, double distance, boolean megaphone) {
        switch (category) {
            case OOC:
            case DATUM:
            case SYSTEM:
            case STAFF:
                return Hearing.FULL;
            case WHISPER:
            case RADIO:
                if (distance <= WHISPER) return Hearing.FULL;
                return distance <= WHISPER_GARBLED ? Hearing.GARBLED : Hearing.NONE;
            case EMOTE:
                return distance <= SAY ? Hearing.FULL : Hearing.NONE;
            case SAY:
                return distance <= (megaphone ? MEGAPHONE : SAY) ? Hearing.FULL : Hearing.NONE;
            default:
                return distance <= SAY ? Hearing.FULL : Hearing.NONE;
        }
    }
}
