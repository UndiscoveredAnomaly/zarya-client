package dev.mirny.zarya.block;

import dev.mirny.zarya.common.Slide;

public final class RfSwap {
    public enum Phase { SEATED, SLIDING_OUT, EMPTY, SLIDING_IN }

    public enum Held { CROWBAR, NEW_MODULE, SPENT_MODULE, OTHER }

    public enum Action { NONE, PULL_OUT, SLIDE_IN }

    public enum Refusal { NEEDS_CROWBAR, OLD_STILL_IN, NEEDS_MODULE, SPENT }

    public record Outcome(Action action, Refusal refusal) {
    }

    public static final int SLIDE_TICKS = Slide.TICKS;

    private static final Outcome NOTHING = new Outcome(Action.NONE, null);

    private Phase phase = Phase.SEATED;

    public Phase phase() {
        return phase;
    }

    public Outcome use(Held held) {
        return switch (phase) {
            case SEATED -> switch (held) {
                case CROWBAR -> {
                    phase = Phase.SLIDING_OUT;
                    yield new Outcome(Action.PULL_OUT, null);
                }
                case NEW_MODULE -> new Outcome(Action.NONE, Refusal.OLD_STILL_IN);
                default -> new Outcome(Action.NONE, Refusal.NEEDS_CROWBAR);
            };
            case EMPTY -> switch (held) {
                case NEW_MODULE -> {
                    phase = Phase.SLIDING_IN;
                    yield new Outcome(Action.SLIDE_IN, null);
                }
                case SPENT_MODULE -> new Outcome(Action.NONE, Refusal.SPENT);
                default -> new Outcome(Action.NONE, Refusal.NEEDS_MODULE);
            };
            default -> NOTHING;
        };
    }

    public boolean moving() {
        return phase == Phase.SLIDING_OUT || phase == Phase.SLIDING_IN;
    }

    public boolean settle() {
        if (!moving()) return false;
        phase = phase == Phase.SLIDING_OUT ? Phase.EMPTY : Phase.SEATED;
        return true;
    }

    public void reset() {
        phase = Phase.SEATED;
    }

    public void restore(int ordinal) {
        phase = ordinal >= 0 && ordinal < Phase.values().length ? Phase.values()[ordinal] : Phase.SEATED;
    }

    public float out(double age) {
        if (phase == Phase.SEATED) return 0;
        if (phase == Phase.EMPTY) return 1;
        float t = Slide.eased(age);
        return phase == Phase.SLIDING_OUT ? t : 1 - t;
    }
}
