package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CyclotronView;

public final class CyclotronState {
    private static volatile CyclotronView view = CyclotronView.EMPTY;

    private CyclotronState() {
    }

    public static void set(CyclotronView next) {
        view = next;
    }

    public static CyclotronView get() {
        return view;
    }

    public static void reset() {
        view = CyclotronView.EMPTY;
    }
}
