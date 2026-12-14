package dev.mirny.zarya.common.chat;

public final class ChatGate {
    private ChatGate() {
    }

    public static boolean allowed(ChatCategory category, boolean oocOn, boolean loocOn, boolean operator) {
        if (operator) return true;
        return switch (category) {
            case OOC -> oocOn;
            case LOOC -> loocOn;
            default -> true;
        };
    }
}
