package dev.mirny.zarya.client.comms;

import java.util.ArrayList;
import java.util.List;

public final class CommsUi {
    public record Hit(String id, float x, float y, float w, float h) {
        public boolean has(float px, float py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    public float mx = -1;
    public float my = -1;

    public void begin() {
        hits.clear();
    }

    public void add(String id, float x, float y, float w, float h) {
        hits.add(new Hit(id, x, y, w, h));
    }

    public boolean hover(float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public String at(float px, float py) {
        for (int i = hits.size() - 1; i >= 0; i--) if (hits.get(i).has(px, py)) return hits.get(i).id();
        return null;
    }
}
