package dev.mirny.zarya.zone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public final class ZoneMap {
    public record Entry(ZoneKind kind, ZoneBox box) {
    }

    private final Map<ZoneKind, List<ZoneBox>> boxes = new EnumMap<>(ZoneKind.class);

    public boolean add(ZoneKind kind, ZoneBox box) {
        List<ZoneBox> list = boxes.computeIfAbsent(kind, k -> new ArrayList<>());
        if (list.contains(box)) return false;
        list.add(box);
        return true;
    }

    public ZoneBox remove(ZoneKind kind, int index) {
        List<ZoneBox> list = boxes.get(kind);
        if (list == null || index < 0 || index >= list.size()) return null;
        ZoneBox removed = list.remove(index);
        if (list.isEmpty()) boxes.remove(kind);
        return removed;
    }

    public int clear(ZoneKind kind) {
        List<ZoneBox> list = boxes.remove(kind);
        return list == null ? 0 : list.size();
    }

    public void clearAll() {
        boxes.clear();
    }

    public List<ZoneBox> boxes(ZoneKind kind) {
        List<ZoneBox> list = boxes.get(kind);
        return list == null ? List.of() : Collections.unmodifiableList(list);
    }

    public int count() {
        int n = 0;
        for (List<ZoneBox> list : boxes.values()) n += list.size();
        return n;
    }

    public boolean isEmpty() {
        return boxes.isEmpty();
    }

    public List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        for (Map.Entry<ZoneKind, List<ZoneBox>> e : boxes.entrySet()) {
            for (ZoneBox box : e.getValue()) out.add(new Entry(e.getKey(), box));
        }
        return out;
    }

    public void replaceAll(List<Entry> entries) {
        boxes.clear();
        for (Entry e : entries) add(e.kind(), e.box());
    }

    public boolean contains(ZoneKind kind, String dimension, int x, int y, int z) {
        for (ZoneBox box : boxes(kind)) {
            if (box.contains(dimension, x, y, z)) return true;
        }
        return false;
    }

    public ZoneKind smallestAt(String dimension, int x, int y, int z) {
        Entry best = null;
        for (Entry entry : entries()) {
            if (entry.box().contains(dimension, x, y, z) && (best == null || entry.box().volume() < best.box().volume())) best = entry;
        }
        return best == null ? null : best.kind();
    }

    public EnumSet<ZoneKind> kindsAt(String dimension, int x, int y, int z) {
        EnumSet<ZoneKind> out = EnumSet.noneOf(ZoneKind.class);
        for (Map.Entry<ZoneKind, List<ZoneBox>> e : boxes.entrySet()) {
            for (ZoneBox box : e.getValue()) {
                if (box.contains(dimension, x, y, z)) {
                    out.add(e.getKey());
                    break;
                }
            }
        }
        return out;
    }
}
