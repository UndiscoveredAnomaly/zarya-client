package dev.mirny.zarya.common.chat;

public final class IntercomInsert {
    public enum Source { HAND, SLOT, NONE }

    private IntercomInsert() {
    }

    public static Source pick(boolean cardInHand, boolean cardInSlot) {
        if (cardInHand) return Source.HAND;
        if (cardInSlot) return Source.SLOT;
        return Source.NONE;
    }
}
