package dev.mirny.zarya.common;

public record Announcement(Source source, String speaker, Level level, String message, Cue cue) {

    public Announcement {
        speaker = speaker == null || speaker.isBlank() ? source.name() : speaker;
    }

    public Announcement(Source source, Level level, String message, Cue cue) {
        this(source, source.name(), level, message, cue);
    }

    public Announcement(Source source, Level level, String message) {
        this(source, source.name(), level, message, Cue.NONE);
    }

    public enum Source {
        DATUM, AEAS, VELVET
    }

    public enum Level {
        NOTICE, CAUTION, WARNING, URGENT, DANGER, CRITICAL
    }

    public enum Cue {
        NONE, STARTUP, IMPORTANT
    }
}
