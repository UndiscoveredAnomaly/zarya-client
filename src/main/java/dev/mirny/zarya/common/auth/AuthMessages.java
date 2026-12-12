package dev.mirny.zarya.common.auth;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class AuthMessages {
    public static final byte[] SUBMIT_AAD = "zarya/auth/submit".getBytes(StandardCharsets.US_ASCII);
    public static final byte[] RESULT_AAD = "zarya/auth/result".getBytes(StandardCharsets.US_ASCII);
    public static final int MAX_FIELD = 256;
    private static final int VERSION = 3;

    public enum Kind {
        LOGIN, SET_PASSWORD, TOKEN
    }

    public record Submit(Kind kind, String password, String code, String newPassword, boolean probe, boolean remember,
            String token, String clientVersion, String clientHash) {
        public byte[] encode() {
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(bytes);
                out.writeByte(VERSION);
                out.writeByte(kind.ordinal());
                writeField(out, password);
                writeField(out, code);
                writeField(out, newPassword);
                out.writeBoolean(probe);
                out.writeBoolean(remember);
                writeField(out, token);
                writeField(out, clientVersion);
                writeField(out, clientHash);
                return bytes.toByteArray();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }

        public static Submit decode(byte[] data) throws AuthException {
            try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
                if (in.readByte() != VERSION) throw new AuthException("unknown message version");
                Kind kind = enumAt(Kind.values(), in.readByte());
                Submit submit = new Submit(kind, readField(in), readField(in), readField(in), in.readBoolean(), in.readBoolean(),
                        readField(in), readField(in), readField(in));
                if (in.available() != 0) throw new AuthException("trailing bytes");
                return submit;
            } catch (IOException e) {
                throw new AuthException("malformed message", e);
            }
        }
    }

    public record Result(AuthStatus status, String registeredName, int attemptsLeft, long lockedUntil, String message,
            String token) {
        public byte[] encode() {
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(bytes);
                out.writeByte(VERSION);
                out.writeByte(status.ordinal());
                writeField(out, registeredName);
                out.writeInt(attemptsLeft);
                out.writeLong(lockedUntil);
                writeField(out, message);
                writeField(out, token);
                return bytes.toByteArray();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }

        public static Result decode(byte[] data) throws AuthException {
            try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
                if (in.readByte() != VERSION) throw new AuthException("unknown message version");
                AuthStatus status = enumAt(AuthStatus.values(), in.readByte());
                Result result = new Result(status, readField(in), in.readInt(), in.readLong(), readField(in), readField(in));
                if (in.available() != 0) throw new AuthException("trailing bytes");
                return result;
            } catch (IOException e) {
                throw new AuthException("malformed message", e);
            }
        }
    }

    private AuthMessages() {
    }

    private static void writeField(DataOutputStream out, String value) throws IOException {
        String text = value == null ? "" : value;
        if (text.length() > MAX_FIELD) throw new IllegalArgumentException("field too long");
        out.writeUTF(text);
    }

    private static String readField(DataInputStream in) throws IOException, AuthException {
        String text = in.readUTF();
        if (text.length() > MAX_FIELD) throw new AuthException("field too long");
        return text;
    }

    private static <T> T enumAt(T[] values, int index) throws AuthException {
        if (index < 0 || index >= values.length) throw new AuthException("unknown value");
        return values[index];
    }
}
