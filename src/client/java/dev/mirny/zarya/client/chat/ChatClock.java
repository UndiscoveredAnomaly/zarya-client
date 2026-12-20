package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.client.ShiftHud;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ChatClock {
    private static final DateTimeFormatter WALL = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);

    private ChatClock() {
    }

    public static String label() {
        if (ShiftHud.number() > 0) return shortClock(ShiftHud.elapsed());
        return LocalTime.now().format(WALL);
    }

    static String shortClock(double seconds) {
        long total = (long) Math.ceil(seconds);
        long hours = total / 3600;
        if (hours > 0) return String.format(Locale.ROOT, "%d:%02d:%02d", hours, total / 60 % 60, total % 60);
        return String.format(Locale.ROOT, "%02d:%02d", total / 60 % 60, total % 60);
    }
}
