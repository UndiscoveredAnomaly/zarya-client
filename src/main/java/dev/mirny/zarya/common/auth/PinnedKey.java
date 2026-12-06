package dev.mirny.zarya.common.auth;

import java.io.IOException;
import java.io.InputStream;
import java.security.PublicKey;

public final class PinnedKey {
    public static final String RESOURCE = "/zarya_auth_public.key";

    private PinnedKey() {
    }

    public static PublicKey load() throws AuthException {
        try (InputStream in = PinnedKey.class.getResourceAsStream(RESOURCE)) {
            if (in == null) throw new AuthException("this build has no pinned server key");
            return AuthKeyFiles.readPublic(in);
        } catch (IOException e) {
            throw new AuthException("could not read the pinned server key", e);
        }
    }
}
