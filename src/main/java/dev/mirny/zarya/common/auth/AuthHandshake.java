package dev.mirny.zarya.common.auth;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class AuthHandshake {
    private static final byte[] LABEL = "zarya-auth-v1".getBytes(StandardCharsets.US_ASCII);
    private static final int NONCE_LENGTH = 32;
    private static final int EPHEMERAL_LENGTH = 44;
    private static final int SIGNATURE_LENGTH = 64;
    private static final SecureRandom RANDOM = new SecureRandom();

    public record Hello(byte[] ephemeral, byte[] nonce, byte[] signature) {
    }

    private AuthHandshake() {
    }

    public static final class Server {
        private final PrivateKey signingKey;
        private KeyPair ephemeral;
        private byte[] ephemeralBytes;
        private byte[] nonce;
        private boolean accepted;

        public Server(PrivateKey signingKey) {
            this.signingKey = signingKey;
        }

        public synchronized Hello hello() {
            if (ephemeral != null) throw new IllegalStateException("hello already sent");
            ephemeral = newEphemeral();
            ephemeralBytes = ephemeral.getPublic().getEncoded();
            nonce = new byte[NONCE_LENGTH];
            RANDOM.nextBytes(nonce);
            return new Hello(ephemeralBytes, nonce, AuthKeys.sign(signingKey, signedData(ephemeralBytes, nonce)));
        }

        public synchronized AuthSession accept(byte[] clientEphemeral) throws AuthException {
            if (ephemeral == null || accepted) throw new AuthException("handshake out of order");
            accepted = true;
            byte[] shared = agree(ephemeral.getPrivate(), clientEphemeral);
            return derive(shared, ephemeralBytes, nonce, clientEphemeral, true);
        }
    }

    public static final class Client {
        private final PublicKey pinned;
        private AuthSession session;

        public Client(PublicKey pinned) {
            this.pinned = pinned;
        }

        public synchronized byte[] reply(Hello hello) throws AuthException {
            if (session != null) throw new AuthException("handshake out of order");
            if (hello.ephemeral() == null || hello.ephemeral().length != EPHEMERAL_LENGTH
                    || hello.nonce() == null || hello.nonce().length != NONCE_LENGTH
                    || hello.signature() == null || hello.signature().length != SIGNATURE_LENGTH) {
                throw new AuthException("malformed hello");
            }
            if (!AuthKeys.verify(pinned, signedData(hello.ephemeral(), hello.nonce()), hello.signature())) {
                throw new AuthException("server signature rejected");
            }
            KeyPair own = newEphemeral();
            byte[] ownBytes = own.getPublic().getEncoded();
            byte[] shared = agree(own.getPrivate(), hello.ephemeral());
            session = derive(shared, hello.ephemeral(), hello.nonce(), ownBytes, false);
            return ownBytes;
        }

        public synchronized AuthSession session() {
            if (session == null) throw new IllegalStateException("no reply sent yet");
            return session;
        }
    }

    private static KeyPair newEphemeral() {
        try {
            return KeyPairGenerator.getInstance("X25519").generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] agree(PrivateKey own, byte[] peerBytes) throws AuthException {
        if (peerBytes == null || peerBytes.length != EPHEMERAL_LENGTH) throw new AuthException("malformed key");
        try {
            PublicKey peer = KeyFactory.getInstance("X25519").generatePublic(new X509EncodedKeySpec(peerBytes));
            KeyAgreement agreement = KeyAgreement.getInstance("X25519");
            agreement.init(own);
            agreement.doPhase(peer, true);
            byte[] shared = agreement.generateSecret();
            int any = 0;
            for (byte b : shared) any |= b;
            if (any == 0) throw new AuthException("degenerate key");
            return shared;
        } catch (GeneralSecurityException e) {
            throw new AuthException("key agreement failed", e);
        }
    }

    private static AuthSession derive(byte[] shared, byte[] serverEphemeral, byte[] nonce, byte[] clientEphemeral,
            boolean server) {
        byte[] transcript = sha256(framed(LABEL, serverEphemeral, nonce, clientEphemeral));
        byte[] prk = hmac(transcript, shared);
        byte[] clientToServer = hmac(prk, "c2s".getBytes(StandardCharsets.US_ASCII), new byte[] {1});
        byte[] serverToClient = hmac(prk, "s2c".getBytes(StandardCharsets.US_ASCII), new byte[] {1});
        return server ? new AuthSession(serverToClient, clientToServer) : new AuthSession(clientToServer, serverToClient);
    }

    private static byte[] signedData(byte[] ephemeral, byte[] nonce) {
        return framed(LABEL, "hello".getBytes(StandardCharsets.US_ASCII), ephemeral, nonce);
    }

    private static byte[] framed(byte[]... parts) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            for (byte[] part : parts) {
                out.writeInt(part.length);
                out.write(part);
            }
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] hmac(byte[] key, byte[]... data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            for (byte[] part : data) mac.update(part);
            return mac.doFinal();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
