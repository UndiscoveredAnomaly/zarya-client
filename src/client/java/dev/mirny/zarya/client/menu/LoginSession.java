package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.common.auth.AuthMessages;

final class LoginSession {
    private static LoginOutcome.Mode mode = LoginOutcome.Mode.LOGIN;
    private static LoginOutcome.Tone tone = LoginOutcome.Tone.NONE;
    private static String message = "";
    private static String username = "";
    private static String loggedPassword = "";
    private static String pendingUsername = "";
    private static String pendingPassword = "";
    private static String pendingToken = "";
    private static String loggedToken = "";
    private static LoginOutcome.Mode pendingFrom = LoginOutcome.Mode.LOGIN;
    private static boolean clearSecrets;

    private LoginSession() {
    }

    static void reset() {
        mode = LoginOutcome.Mode.LOGIN;
        tone = LoginOutcome.Tone.NONE;
        message = "";
        username = "";
        loggedPassword = "";
        pendingUsername = "";
        pendingPassword = "";
        pendingToken = "";
        loggedToken = "";
        pendingFrom = LoginOutcome.Mode.LOGIN;
        clearSecrets = false;
    }

    static LoginOutcome.Mode mode() {
        return mode;
    }

    static LoginOutcome.Tone tone() {
        return tone;
    }

    static String message() {
        return message;
    }

    static String username() {
        return username;
    }

    static String loggedPassword() {
        return loggedPassword;
    }

    static String loggedToken() {
        return loggedToken;
    }

    static boolean usedToken() {
        return !pendingToken.isEmpty();
    }

    static String pendingUsername() {
        return pendingUsername;
    }

    static boolean loggedIn() {
        return mode == LoginOutcome.Mode.LOGGED_IN;
    }

    static void setMode(LoginOutcome.Mode value) {
        mode = value;
        tone = LoginOutcome.Tone.NONE;
        message = "";
    }

    static void notice(String text, LoginOutcome.Tone value) {
        message = text;
        tone = value;
    }

    static void begin(LoginOutcome.Mode from, String user, String password) {
        pendingFrom = from;
        pendingUsername = user;
        pendingPassword = password;
        pendingToken = "";
        username = user;
    }

    static void beginToken(LoginOutcome.Mode from, String user, String token) {
        pendingFrom = from;
        pendingUsername = user;
        pendingPassword = "";
        pendingToken = token;
        username = user;
    }

    static void finish(AuthMessages.Result result, String disconnectReason) {
        LoginOutcome.Outcome o;
        if (result != null) o = LoginOutcome.ofResult(result, pendingFrom, pendingUsername);
        else if (disconnectReason != null) o = LoginOutcome.ofDisconnect(disconnectReason, pendingFrom, pendingUsername);
        else o = LoginOutcome.cancelled(pendingFrom, pendingUsername);
        mode = o.mode();
        tone = o.tone();
        message = o.message();
        username = o.username();
        clearSecrets = o.clearSecrets();
        if (o.mode() == LoginOutcome.Mode.LOGGED_IN) {
            if (pendingFrom != LoginOutcome.Mode.LOGGED_IN) {
                loggedPassword = pendingPassword;
                loggedToken = pendingToken;
            }
        } else {
            loggedPassword = "";
            loggedToken = "";
        }
    }

    static void logout() {
        mode = LoginOutcome.Mode.LOGIN;
        tone = LoginOutcome.Tone.NONE;
        message = "";
        loggedPassword = "";
        loggedToken = "";
        clearSecrets = true;
    }

    static boolean takeClearSecrets() {
        boolean value = clearSecrets;
        clearSecrets = false;
        return value;
    }
}
