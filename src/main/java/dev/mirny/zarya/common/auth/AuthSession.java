package dev.mirny.zarya.common.auth;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AuthSession {
    private static final int TAG_BITS = 128;
    private static final int NONCE_LENGTH = 12;

    private final SecretKeySpec sendKey;
    private final SecretKeySpec receiveKey;
    private long sendCounter;
    private long receiveCounter;

    AuthSession(byte[] sendKey, byte[] receiveKey) {
        this.sendKey = new SecretKeySpec(sendKey, "AES");
        this.receiveKey = new SecretKeySpec(receiveKey, "AES");
    }

    public synchronized byte[] seal(byte[] plain, byte[] aad) {
        if (sendCounter < 0) throw new IllegalStateException("session exhausted");
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, sendKey, new GCMParameterSpec(TAG_BITS, nonce(sendCounter)));
            cipher.updateAAD(aad);
            byte[] sealed = cipher.doFinal(plain);
            sendCounter++;
            return sealed;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public synchronized byte[] open(byte[] sealed, byte[] aad) throws AuthException {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, receiveKey, new GCMParameterSpec(TAG_BITS, nonce(receiveCounter)));
            cipher.updateAAD(aad);
            byte[] plain = cipher.doFinal(sealed);
            receiveCounter++;
            return plain;
        } catch (GeneralSecurityException e) {
            throw new AuthException("message rejected", e);
        }
    }

    private static byte[] nonce(long counter) {
        return ByteBuffer.allocate(NONCE_LENGTH).putInt(0).putLong(counter).array();
    }
}
