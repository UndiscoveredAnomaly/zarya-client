package dev.mirny.zarya.panel;

public interface DeckState {
    int state(int index);

    void set(int index, int value);

    void cycle(int index, int count);

    boolean isPressed(int index, long now);

    void press(int index, long now);
}
