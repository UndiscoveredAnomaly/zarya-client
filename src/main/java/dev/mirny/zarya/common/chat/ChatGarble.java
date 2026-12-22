package dev.mirny.zarya.common.chat;

import java.util.Random;

public final class ChatGarble {
    public static final double SHARE = 0.7;

    public static final String STATIC = "&$#@%";

    private ChatGarble() {
    }

    public static String garble(String text, long seed) {
        Random random = new Random(seed);
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(Character.isLetterOrDigit(c) && random.nextDouble() < SHARE ? '-' : c);
        }
        return out.toString();
    }

    public static String corrupt(String text, long seed) {
        Random random = new Random(seed);
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean lost = Character.isLetterOrDigit(c) && random.nextDouble() < SHARE;
            out.append(lost ? STATIC.charAt(random.nextInt(STATIC.length())) : c);
        }
        return out.toString();
    }
}
