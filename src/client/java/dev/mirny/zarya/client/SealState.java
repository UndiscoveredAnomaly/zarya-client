package dev.mirny.zarya.client;

import dev.mirny.zarya.common.SealSequence;

public final class SealState {
    private static volatile SealSequence view = new SealSequence();

    private SealState() {
    }

    public static void set(byte[] data) {
        SealSequence next = new SealSequence();
        next.fromBytes(data);
        view = next;
    }

    public static SealSequence get() {
        return view;
    }

    public static void reset() {
        view = new SealSequence();
    }
}
