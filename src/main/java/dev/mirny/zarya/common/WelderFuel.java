package dev.mirny.zarya.common;

public record WelderFuel(int units, int burned) {
    public static final int BURN_SECONDS = 5;

    public static WelderFuel full(int capacity) {
        return new WelderFuel(capacity, 0);
    }

    public boolean empty() {
        return units <= 0;
    }

    public WelderFuel second(boolean lit, boolean regenerates, int capacity) {
        WelderFuel next = lit ? burn() : this;
        return regenerates && next.units < capacity ? new WelderFuel(next.units + 1, next.burned) : next;
    }

    public WelderFuel spend() {
        return new WelderFuel(Math.max(0, units - 1), 0);
    }

    private WelderFuel burn() {
        return burned + 1 < BURN_SECONDS ? new WelderFuel(units, burned + 1) : new WelderFuel(Math.max(0, units - 1), 0);
    }

    public int quarters(int capacity) {
        return (units * 4 + capacity - 1) / capacity;
    }

    public int percent(int capacity) {
        return units * 100 / capacity;
    }
}
