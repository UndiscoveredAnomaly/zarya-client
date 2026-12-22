package dev.mirny.zarya.access;

import java.util.HashMap;
import java.util.Map;

public final class LinkBook {
    public record Group(boolean on, long until) {
        public boolean onAt(long now) {
            return on && (until == 0 || now < until);
        }
    }

    private static final Group OFF = new Group(false, 0);

    private final Map<Integer, Group> groups = new HashMap<>();
    private int lastId;

    public int newId() {
        return ++lastId;
    }

    public int lastId() {
        return lastId;
    }

    public void restoreLastId(int id) {
        lastId = id;
    }

    public Map<Integer, Group> groups() {
        return groups;
    }

    public boolean exists(int id) {
        return groups.containsKey(id);
    }

    public boolean on(int id, long now) {
        return groups.getOrDefault(id, OFF).onAt(now);
    }

    public void allOff() {
        groups.replaceAll((id, group) -> OFF);
    }

    public void set(int id, boolean on, long until) {
        groups.put(id, new Group(on, until));
    }
}
