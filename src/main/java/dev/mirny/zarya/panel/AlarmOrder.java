package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.AlarmSound;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class AlarmOrder {
    private final List<Station.Tile> order = new ArrayList<>();

    public Map<AlarmSound, Station.Tile> update(List<Station.Tile> ringing) {
        order.retainAll(ringing);
        for (int i = ringing.size() - 1; i >= 0; i--) if (!order.contains(ringing.get(i))) order.add(ringing.get(i));
        Map<AlarmSound, Station.Tile> newest = new EnumMap<>(AlarmSound.class);
        for (Station.Tile t : order) newest.put(t.alarm().sound, t);
        return newest;
    }
}
