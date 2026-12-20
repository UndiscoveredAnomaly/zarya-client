package dev.mirny.zarya.client.comms;

import dev.mirny.zarya.common.RequisitionView;

public final class RequisitionState {
    private static RequisitionView view = RequisitionView.EMPTY;

    private RequisitionState() {
    }

    public static void set(RequisitionView next) {
        view = next;
    }

    static RequisitionView view() {
        return view;
    }
}
