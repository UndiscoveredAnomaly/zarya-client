package dev.mirny.zarya.block;

import java.util.Random;

public final class QpuSwap {
    public enum Phase { SEATED, RED, OUT, EMPTY, GREEN }

    public enum Press { IGNORED, CLEARED, COMPLETE }

    public enum Held { NOTHING, NEW_QPU, SPENT_QPU, OTHER }

    public enum Action { NONE, TAKE_OLD, INSERT_NEW }

    public record Outcome(Action action, String refusal) {
    }

    public static final int BUTTONS = 256;
    public static final int LIT = 10;

    private Phase phase = Phase.SEATED;
    private final boolean[] lit = new boolean[BUTTONS];
    private int remaining;

    public Phase phase() {
        return phase;
    }

    public boolean isLit(int button) {
        return button >= 0 && button < BUTTONS && lit[button];
    }

    public int remaining() {
        return remaining;
    }

    public boolean arm(Random rng) {
        if (phase != Phase.SEATED) return false;
        light(rng);
        phase = Phase.RED;
        return true;
    }

    public void disarm() {
        if (phase != Phase.RED) return;
        clear();
        phase = Phase.SEATED;
    }

    public Press press(int button) {
        if ((phase != Phase.RED && phase != Phase.GREEN) || !isLit(button)) return Press.IGNORED;
        lit[button] = false;
        remaining--;
        if (remaining > 0) return Press.CLEARED;
        phase = phase == Phase.RED ? Phase.OUT : Phase.SEATED;
        return Press.COMPLETE;
    }

    public Outcome use(Held held, Random rng) {
        switch (phase) {
            case OUT -> {
                if (held == Held.NOTHING) {
                    phase = Phase.EMPTY;
                    return new Outcome(Action.TAKE_OLD, null);
                }
                if (held == Held.NEW_QPU) return new Outcome(Action.NONE, "The old unit is still in the bay.");
                return new Outcome(Action.NONE, null);
            }
            case EMPTY -> {
                switch (held) {
                    case NEW_QPU -> {
                        light(rng);
                        phase = Phase.GREEN;
                        return new Outcome(Action.INSERT_NEW, null);
                    }
                    case SPENT_QPU -> {
                        return new Outcome(Action.NONE, "That unit is burnt out.");
                    }
                    case OTHER -> {
                        return new Outcome(Action.NONE, "That does not fit.");
                    }
                    default -> {
                        return new Outcome(Action.NONE, null);
                    }
                }
            }
            default -> {
                return new Outcome(Action.NONE, null);
            }
        }
    }

    public boolean hasUnit() {
        return phase == Phase.SEATED || phase == Phase.RED || phase == Phase.OUT || phase == Phase.GREEN;
    }

    public boolean unitSeated() {
        return phase == Phase.SEATED || phase == Phase.RED;
    }

    public void reset() {
        clear();
        phase = Phase.SEATED;
    }

    public long[] litBits() {
        long[] bits = new long[BUTTONS / 64];
        for (int i = 0; i < BUTTONS; i++) if (lit[i]) bits[i >> 6] |= 1L << (i & 63);
        return bits;
    }

    public void restore(int phaseOrdinal, long[] bits) {
        clear();
        phase = phaseOrdinal >= 0 && phaseOrdinal < Phase.values().length ? Phase.values()[phaseOrdinal] : Phase.SEATED;
        if (phase == Phase.RED || phase == Phase.GREEN) {
            for (int i = 0; i < BUTTONS && (i >> 6) < bits.length; i++) {
                if ((bits[i >> 6] & (1L << (i & 63))) != 0) {
                    lit[i] = true;
                    remaining++;
                }
            }
            if (remaining == 0) phase = phase == Phase.RED ? Phase.OUT : Phase.SEATED;
        }
    }

    private void light(Random rng) {
        clear();
        while (remaining < LIT) {
            int i = rng.nextInt(BUTTONS);
            if (!lit[i]) {
                lit[i] = true;
                remaining++;
            }
        }
    }

    private void clear() {
        java.util.Arrays.fill(lit, false);
        remaining = 0;
    }
}
