package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.net.CharacterPayload;

public final class CharacterState {
    private static volatile CharacterPayload data;

    private CharacterState() {
    }

    public static void set(CharacterPayload payload) {
        data = payload;
    }

    public static CharacterPayload get() {
        return data;
    }

    public static boolean has() {
        CharacterPayload p = data;
        return p != null && p.active() >= 0 && !p.name().isBlank();
    }

    public static String activeName() {
        CharacterPayload p = data;
        return p == null || p.active() < 0 ? "" : p.name();
    }
}
