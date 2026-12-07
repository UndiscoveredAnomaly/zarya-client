package dev.mirny.zarya.block;

public final class FuelPortHatch {
    public enum State { CLOSED, OPEN_FULL, OPEN_EMPTY }

    public enum Held { NOTHING, FRESH_CELL, SPENT_CELL, OTHER }

    public enum Action { NONE, OPEN, TAKE, INSERT, CLOSE }

    public record Outcome(Action action, String refusal) {
    }

    private static final Outcome NOTHING = new Outcome(Action.NONE, null);

    private FuelPortHatch() {
    }

    private static Outcome refuse(String message) {
        return new Outcome(Action.NONE, message);
    }

    public static Outcome use(State state, boolean sneaking, Held held, String openRefusal) {
        switch (state) {
            case CLOSED -> {
                if (sneaking && held == Held.NOTHING) {
                    return openRefusal != null ? refuse(openRefusal) : new Outcome(Action.OPEN, null);
                }
                if (!sneaking && held == Held.NOTHING) return refuse("The cell is locked. Sneak and use it to unfold the handle.");
                return NOTHING;
            }
            case OPEN_FULL -> {
                if (sneaking) return held == Held.NOTHING ? new Outcome(Action.CLOSE, null) : NOTHING;
                return switch (held) {
                    case NOTHING -> new Outcome(Action.TAKE, null);
                    case FRESH_CELL -> refuse("The old cell is still in there.");
                    default -> NOTHING;
                };
            }
            case OPEN_EMPTY -> {
                if (sneaking) return held == Held.NOTHING ? refuse("There is no fuel cell in the port.") : NOTHING;
                return switch (held) {
                    case FRESH_CELL -> new Outcome(Action.INSERT, null);
                    case SPENT_CELL -> refuse("That one is burnt out.");
                    case OTHER -> refuse("That does not fit.");
                    default -> NOTHING;
                };
            }
            default -> throw new IllegalStateException();
        }
    }
}
