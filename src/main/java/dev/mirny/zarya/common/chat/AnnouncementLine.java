package dev.mirny.zarya.common.chat;

import dev.mirny.zarya.common.Announcement;

public final class AnnouncementLine {
    private AnnouncementLine() {
    }

    public static String tag(Announcement a) {
        return a.speaker() + " | " + a.level().name();
    }

    public static boolean loud(Announcement a) {
        return a.level() == Announcement.Level.CRITICAL;
    }
}
