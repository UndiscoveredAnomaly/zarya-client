package dev.mirny.zarya.common;

public record Announcement(Source source, String speaker, Level level, String message, Cue cue, Scope scope) {

    public Announcement {
        speaker = speaker == null || speaker.isBlank() ? source.name() : speaker;
        scope = scope == null ? Scope.ALL : scope;
    }

    public Announcement(Source source, String speaker, Level level, String message, Cue cue) {
        this(source, speaker, level, message, cue, Scope.ALL);
    }

    public Announcement(Source source, Level level, String message, Cue cue) {
        this(source, source.name(), level, message, cue, Scope.ALL);
    }

    public Announcement(Source source, Level level, String message) {
        this(source, source.name(), level, message, Cue.NONE, Scope.ALL);
    }

    public enum Source {
        DATUM, AEAS, VELVET, CYCLO, SYNTH
    }

    public enum Level {
        NOTICE, CAUTION, WARNING, URGENT, DANGER, CRITICAL
    }

    public enum Cue {
        NONE, SILENT, STARTUP, IMPORTANT
    }

    public enum Scope {
        ALL, RESEARCH, SYNTH
    }
}
