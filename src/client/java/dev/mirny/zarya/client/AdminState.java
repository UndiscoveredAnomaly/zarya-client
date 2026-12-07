package dev.mirny.zarya.client;

import dev.mirny.zarya.common.AdminView;

public final class AdminState {
    private static volatile AdminView view = AdminView.EMPTY;

    private AdminState() {
    }

    public static void set(AdminView next) {
        view = next;
    }

    public static AdminView get() {
        return view;
    }

    public static void reset() {
        view = AdminView.EMPTY;
    }
}
