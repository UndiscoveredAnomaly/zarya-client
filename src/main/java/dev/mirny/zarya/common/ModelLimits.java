package dev.mirny.zarya.common;

public final class ModelLimits {
    public static final int CHUNK_SIZE = 30000;
    public static final int MAX_FIGURA = 256 * 1024;
    public static final int MAX_CPM = 256 * 1024;
    public static final int MAX_CPM_DATA_BLOCK = MAX_CPM - 64;
    public static final int MAX_LINK = 255;
    public static final int MAX_DATA_PAYLOAD = 1024 * 1024;
    public static final int MAX_NAME = 64;
    public static final int HASH_LENGTH = 64;
    public static final int MAX_NBT_BYTES = 4 * 1024 * 1024;
    public static final int PING_MAX_BYTES = 1024;
    public static final int PING_PER_SECOND = 32;
    public static final long UPLOAD_COOLDOWN_MS = 3000;
    public static final long TRANSFER_TIMEOUT_MS = 30000;

    private ModelLimits() {
    }

    public static int maxSize(ModelKind kind) {
        return switch (kind) {
            case FIGURA -> MAX_FIGURA;
            case CPM -> MAX_CPM;
            case NONE -> 0;
        };
    }

    public static boolean validHash(String hash) {
        if (hash == null || hash.length() != HASH_LENGTH) return false;
        for (int i = 0; i < hash.length(); i++) {
            char c = hash.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f'))) return false;
        }
        return true;
    }
}
