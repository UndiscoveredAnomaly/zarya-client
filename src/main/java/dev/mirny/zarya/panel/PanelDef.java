package dev.mirny.zarya.panel;

import java.util.List;

public record PanelDef(String id, String title, int width, List<Control> controls, List<Dial> dials, List<Lamp> lamps,
                       int height, float deckY, float towerZ, Station station) {

    public PanelDef(String id, String title, int width, List<Control> controls, List<Dial> dials, List<Lamp> lamps) {
        this(id, title, width, controls, dials, lamps, 1, Deck.Y0, 16F, null);
    }

    public PanelDef(String id, String title, int width, List<Control> controls) {
        this(id, title, width, controls, List.of(), List.of());
    }

    public int presses() {
        return station == null ? controls.size() : station.spots().size();
    }

    public String blockId() {
        return "panel_" + id;
    }

    public int hit(float a, float b) {
        int best = -1;
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i < controls.size(); i++) {
            Control c = controls.get(i);
            if (!c.contains(a, b)) continue;
            float dx = a - (c.a0() + c.a1()) / 2;
            float dy = b - (c.b0() + c.b1()) / 2;
            float d = dx * dx + dy * dy;
            if (d < bestDistance) {
                bestDistance = d;
                best = i;
            }
        }
        return best;
    }

    public int indexOf(String controlId) {
        for (int i = 0; i < controls.size(); i++) if (controls.get(i).id().equals(controlId)) return i;
        return -1;
    }
}
