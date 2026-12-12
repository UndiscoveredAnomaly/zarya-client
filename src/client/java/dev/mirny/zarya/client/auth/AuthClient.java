package dev.mirny.zarya.client.auth;

import dev.mirny.zarya.common.auth.AuthException;
import dev.mirny.zarya.common.auth.AuthHandshake;
import dev.mirny.zarya.common.auth.AuthMessages;
import dev.mirny.zarya.common.auth.AuthSession;
import dev.mirny.zarya.common.auth.PinnedKey;
import dev.mirny.zarya.net.AuthHelloPayload;
import dev.mirny.zarya.net.AuthKeyPayload;
import dev.mirny.zarya.net.AuthResultPayload;
import dev.mirny.zarya.net.AuthSubmitPayload;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class AuthClient {
    public record Credentials(String username, AuthMessages.Kind kind, String password, String code,
            String newPassword, boolean probe, boolean remember, String token) {
    }

    private static volatile Credentials credentials;
    private static volatile AuthSession session;
    private static volatile AuthMessages.Result lastResult;

    private AuthClient() {
    }

    public static void set(Credentials value) {
        credentials = value;
        lastResult = null;
    }

    public static void resetResult() {
        lastResult = null;
    }

    public static void clear() {
        credentials = null;
        session = null;
        lastResult = null;
    }

    public static AuthMessages.Result lastResult() {
        return lastResult;
    }

    public static String loginName(String launcherName) {
        Credentials c = current();
        return c == null ? launcherName : c.username();
    }

    private static Credentials current() {
        Credentials c = credentials;
        if (c != null) return c;
        String user = System.getProperty("zarya.auth.user");
        String password = System.getProperty("zarya.auth.password");
        String code = System.getProperty("zarya.auth.code");
        String newPassword = System.getProperty("zarya.auth.newPassword");
        String token = System.getProperty("zarya.auth.token");
        boolean probe = Boolean.getBoolean("zarya.auth.probe");
        boolean remember = Boolean.getBoolean("zarya.auth.remember");
        if (user != null && token != null) {
            return new Credentials(user, AuthMessages.Kind.TOKEN, "", "", "", probe, false, token);
        }
        if (user != null && code != null && newPassword != null) {
            return new Credentials(user, AuthMessages.Kind.SET_PASSWORD, "", code, newPassword, probe, remember, "");
        }
        if (user == null || password == null) return null;
        return new Credentials(user, AuthMessages.Kind.LOGIN, password, "", "", probe, remember, "");
    }

    public static void onHello(AuthHelloPayload payload, IPayloadContext context) {
        Credentials c = current();
        if (c == null) {
            context.disconnect(Component.literal("You are not logged in. Log in on the main menu."));
            return;
        }
        try {
            AuthHandshake.Client client = new AuthHandshake.Client(PinnedKey.load());
            byte[] key = client.reply(new AuthHandshake.Hello(payload.ephemeral(), payload.nonce(), payload.signature()));
            AuthSession opened = client.session();
            session = opened;
            AuthMessages.Submit submit = new AuthMessages.Submit(c.kind(), c.password(), c.code(), c.newPassword(), c.probe(),
                    c.remember(), c.token(), ClientIntegrity.version(), ClientIntegrity.hash());
            context.reply(new AuthKeyPayload(key));
            context.reply(new AuthSubmitPayload(opened.seal(submit.encode(), AuthMessages.SUBMIT_AAD)));
        } catch (AuthException e) {
            context.disconnect(Component.literal("This server could not be verified. Update your client."));
        } catch (IllegalArgumentException e) {
            context.disconnect(Component.literal("That login is too long to send."));
        }
    }

    public static void onResult(AuthResultPayload payload, IPayloadContext context) {
        AuthSession opened = session;
        if (opened == null) return;
        try {
            lastResult = AuthMessages.Result.decode(opened.open(payload.sealed(), AuthMessages.RESULT_AAD));
        } catch (AuthException e) {
            lastResult = null;
        }
    }
}
