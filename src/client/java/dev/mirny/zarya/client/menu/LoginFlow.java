package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.client.auth.AuthClient;
import dev.mirny.zarya.common.auth.AuthMessages;

final class LoginFlow {
    enum Purpose {
        PROBE, PLAY
    }

    record Finished(Purpose purpose, AuthMessages.Result result, String reason) {
    }

    private static boolean active;
    private static Purpose purpose = Purpose.PROBE;
    private static String reason;

    private LoginFlow() {
    }

    static void start(Purpose value) {
        active = true;
        purpose = value;
        reason = null;
        AuthClient.resetResult();
    }

    static boolean active() {
        return active;
    }

    static Purpose purpose() {
        return purpose;
    }

    static void noteDisconnect(String text) {
        reason = text;
    }

    static void joined() {
        active = false;
        reason = null;
    }

    static Finished finish() {
        if (!active) return null;
        active = false;
        Finished finished = new Finished(purpose, AuthClient.lastResult(), reason);
        reason = null;
        return finished;
    }
}
