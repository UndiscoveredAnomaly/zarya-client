package dev.mirny.zarya.client.menu;

import java.util.function.IntPredicate;

final class TextModel {
    private final StringBuilder text = new StringBuilder();
    private final int maxLength;
    private final IntPredicate allowed;
    private int cursor;

    TextModel(int maxLength, IntPredicate allowed) {
        this.maxLength = maxLength;
        this.allowed = allowed;
    }

    String text() {
        return text.toString();
    }

    int length() {
        return text.length();
    }

    int cursor() {
        return cursor;
    }

    void set(String value) {
        clear();
        insert(value);
    }

    void clear() {
        text.setLength(0);
        cursor = 0;
    }

    boolean insert(String value) {
        if (value == null) return false;
        boolean changed = false;
        for (int i = 0; i < value.length() && text.length() < maxLength; i++) {
            char c = value.charAt(i);
            if (c < 32 || c == 127 || !allowed.test(c)) continue;
            text.insert(cursor++, c);
            changed = true;
        }
        return changed;
    }

    boolean backspace() {
        if (cursor == 0) return false;
        text.deleteCharAt(--cursor);
        return true;
    }

    boolean delete() {
        if (cursor >= text.length()) return false;
        text.deleteCharAt(cursor);
        return true;
    }

    void left() {
        if (cursor > 0) cursor--;
    }

    void right() {
        if (cursor < text.length()) cursor++;
    }

    void home() {
        cursor = 0;
    }

    void end() {
        cursor = text.length();
    }
}
