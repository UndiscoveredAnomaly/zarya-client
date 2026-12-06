package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.common.auth.AuthMessages;
import dev.mirny.zarya.common.auth.AuthStatus;
import java.util.Locale;

final class LoginOutcome {
    enum Mode {
        LOGIN, FIRST_TIME, LOGGED_IN
    }

    enum Tone {
        NONE, INFO, ERROR
    }

    record Outcome(Mode mode, Tone tone, String message, boolean clearSecrets, String username) {
    }

    private static final int MAX_REASON = 200;

    private LoginOutcome() {
    }

    static Outcome ofResult(AuthMessages.Result r, Mode from, String typedUsername) {
        String message = r.message() == null || r.message().isBlank() ? fallback(r) : r.message();
        String registered = r.registeredName() == null || r.registeredName().isBlank() ? typedUsername : r.registeredName();
        Mode loggedOutFrom = from == Mode.LOGGED_IN ? Mode.LOGIN : from;
        return switch (r.status()) {
            case OK -> new Outcome(Mode.LOGGED_IN, Tone.NONE, "", true, registered);
            case NEEDS_PASSWORD -> new Outcome(Mode.FIRST_TIME, Tone.INFO, message, true, typedUsername);
            case WRONG_CASE -> new Outcome(loggedOutFrom, Tone.ERROR, message, false, registered);
            case BAD_CODE, WEAK_PASSWORD -> new Outcome(Mode.FIRST_TIME, Tone.ERROR, message, true, typedUsername);
            case PENDING -> new Outcome(Mode.LOGIN, Tone.INFO, message, true, typedUsername);
            case WRONG_PASSWORD, LOCKED, NOT_REGISTERED, DENIED, BANNED, NOT_APPROVED ->
                    new Outcome(Mode.LOGIN, Tone.ERROR, message, true, typedUsername);
            case BAD_TOKEN -> new Outcome(Mode.LOGIN, Tone.INFO, message, true, typedUsername);
            case UNAVAILABLE, BAD_REQUEST, BUSY -> new Outcome(from, Tone.ERROR, message, false, typedUsername);
        };
    }

    static boolean dropsSavedLogin(AuthStatus status) {
        return switch (status) {
            case OK, UNAVAILABLE, BAD_REQUEST, BUSY, LOCKED -> false;
            default -> true;
        };
    }

    static Outcome ofDisconnect(String reason, Mode from, String typedUsername) {
        return new Outcome(from, Tone.ERROR, friendly(reason), false, typedUsername);
    }

    static Outcome cancelled(Mode from, String typedUsername) {
        return new Outcome(from, Tone.NONE, "", false, typedUsername);
    }

    static String friendly(String reason) {
        String text = reason == null ? "" : reason.replaceAll("\\s+", " ").trim();
        if (text.isEmpty()) return "Disconnected.";
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("connection refused") || lower.contains("failed to connect") || lower.contains("connect timed out")
                || lower.contains("unknown host") || lower.contains("no route to host") || lower.contains("can't resolve")) {
            return "Cannot reach the server.";
        }
        return text.length() <= MAX_REASON ? text : text.substring(0, MAX_REASON - 3) + "...";
    }

    private static String fallback(AuthMessages.Result r) {
        return switch (r.status()) {
            case OK -> "";
            case UNAVAILABLE -> "The login system is not available. Try again later.";
            default -> "Login refused.";
        };
    }
}
