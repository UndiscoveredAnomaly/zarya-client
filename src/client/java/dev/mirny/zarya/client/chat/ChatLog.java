package dev.mirny.zarya.client.chat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class ChatLog {
    public static final int CAPACITY = 500;

    private static final ArrayDeque<ChatEntry> ENTRIES = new ArrayDeque<>();
    private static int revision;

    private ChatLog() {
    }

    public static synchronized void add(ChatEntry entry) {
        if (ENTRIES.size() >= CAPACITY) ENTRIES.removeFirst();
        ENTRIES.addLast(entry);
        revision++;
    }

    public static synchronized List<ChatEntry> snapshot() {
        return new ArrayList<>(ENTRIES);
    }

    public static synchronized int size() {
        return ENTRIES.size();
    }

    public static synchronized int revision() {
        return revision;
    }

    public static synchronized void clear() {
        ENTRIES.clear();
        revision++;
    }
}
