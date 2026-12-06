package dev.mirny.zarya.common.auth;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.List;

public final class AuthKeyFiles {
    private static final String PRIVATE_HEADER = "zarya-auth-ed25519-private";
    private static final String PUBLIC_HEADER = "zarya-auth-ed25519-public";

    private AuthKeyFiles() {
    }

    public static void write(Path privateFile, Path publicFile, KeyPair pair, boolean force) throws IOException {
        if (!force && Files.exists(privateFile)) throw new FileAlreadyExistsException(privateFile.toString());
        writeText(privateFile, PRIVATE_HEADER, pair.getPrivate().getEncoded());
        try {
            Files.setPosixFilePermissions(privateFile, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException ignored) {

        }
        writeText(publicFile, PUBLIC_HEADER, pair.getPublic().getEncoded());
    }

    public static PrivateKey readPrivate(Path file) throws IOException, AuthException {
        return AuthKeys.privateKey(decode(Files.readAllLines(file, StandardCharsets.US_ASCII), PRIVATE_HEADER));
    }

    public static PublicKey readPublic(Path file) throws IOException, AuthException {
        return AuthKeys.publicKey(decode(Files.readAllLines(file, StandardCharsets.US_ASCII), PUBLIC_HEADER));
    }

    public static PublicKey readPublic(InputStream in) throws IOException, AuthException {
        String text = new String(in.readAllBytes(), StandardCharsets.US_ASCII);
        return AuthKeys.publicKey(decode(text.lines().toList(), PUBLIC_HEADER));
    }

    private static void writeText(Path file, String header, byte[] key) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(file, header + "\n" + Base64.getEncoder().encodeToString(key) + "\n", StandardCharsets.US_ASCII);
    }

    private static byte[] decode(List<String> lines, String header) throws AuthException {
        if (lines.isEmpty() || !lines.get(0).trim().equals(header)) throw new AuthException("wrong key file type");
        StringBuilder body = new StringBuilder();
        for (int i = 1; i < lines.size(); i++) body.append(lines.get(i).trim());
        try {
            return Base64.getDecoder().decode(body.toString());
        } catch (IllegalArgumentException e) {
            throw new AuthException("key file is not valid base64", e);
        }
    }
}
