package dev.mirny.zarya.block;

public final class MrsaHatch {
    public enum State { CLOSED, OPEN_OLD, OPEN_EMPTY, OPEN_NEW }

    public enum Held { NOTHING, NEW_CAPACITOR, SPENT_CAPACITOR, OTHER }

    public enum Action { NONE, OPEN, TAKE_OLD, INSERT_NEW, CLOSE_UNCHANGED, CLOSE_DONE }

    public record Outcome(State next, Action action, String refusal) {
    }

    private MrsaHatch() {
    }

    private static Outcome nothing(State s) {
        return new Outcome(s, Action.NONE, null);
    }

    private static Outcome refuse(State s, String message) {
        return new Outcome(s, Action.NONE, message);
    }

    public static Outcome use(State state, boolean sneaking, Held held, String emergencyRefusal) {
        switch (state) {
            case CLOSED -> {
                if (sneaking && held == Held.NOTHING) {
                    return emergencyRefusal != null ? refuse(state, emergencyRefusal) : new Outcome(State.OPEN_OLD, Action.OPEN, null);
                }
                return nothing(state);
            }
            case OPEN_OLD -> {
                if (sneaking) {
                    return held == Held.NOTHING ? new Outcome(State.CLOSED, Action.CLOSE_UNCHANGED, null) : nothing(state);
                }
                return switch (held) {
                    case NOTHING -> new Outcome(State.OPEN_EMPTY, Action.TAKE_OLD, null);
                    case NEW_CAPACITOR -> refuse(state, "The old capacitor is still in there.");
                    default -> nothing(state);
                };
            }
            case OPEN_EMPTY -> {
                if (sneaking) {
                    return held == Held.NOTHING ? refuse(state, "There is no capacitor in the slot.") : nothing(state);
                }
                return switch (held) {
                    case NEW_CAPACITOR -> new Outcome(State.OPEN_NEW, Action.INSERT_NEW, null);
                    case SPENT_CAPACITOR -> refuse(state, "That one is burnt out.");
                    case OTHER -> refuse(state, "That does not fit.");
                    default -> nothing(state);
                };
            }
            case OPEN_NEW -> {
                if (sneaking && held == Held.NOTHING) return new Outcome(State.CLOSED, Action.CLOSE_DONE, null);
                return nothing(state);
            }
            default -> throw new IllegalStateException();
        }
    }
}
