package dev.mirny.zarya.common.chat;

public final class LobbyChat {
    public static final String ARRIVALS = "Arrivals System";

    private LobbyChat() {
    }

    public static boolean shows(ChatCategory category, String speaker, boolean radioBypass) {
        return radioBypass || category != ChatCategory.RADIO || ARRIVALS.equals(speaker);
    }

    public static String outgoing(String typed, boolean radioBypass) {
        if (typed.startsWith("/") || typed.startsWith("{") || typed.startsWith("[")) return typed;
        if (radioBypass && ChatPrefix.parse(typed).category() == ChatCategory.RADIO) return typed;
        return "[ " + typed;
    }
}
