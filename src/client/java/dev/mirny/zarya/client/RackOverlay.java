package dev.mirny.zarya.client;

import dev.mirny.zarya.panel.Lamp;
import dev.mirny.zarya.panel.PanelDefs;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

final class RackOverlay {
    private static final ConcurrentHashMap<String, RackOverlay> CACHE = new ConcurrentHashMap<>();

    final PanelModel model;
    final int lampsTexture;
    final String[] lampId;
    final int[] lampPart;
    final float[] du;
    final float[] dv;
    final int[] coverPart;

    private RackOverlay(String id, PanelModel model) {
        this.model = model;
        int lamps = -1;
        for (int t = 0; t < model.textureNames.length; t++) {
            if (model.textureNames[t].equals("lamps")) lamps = t;
        }
        this.lampsTexture = lamps;
        List<Lamp> all = PanelDefs.lampsOf(id);
        List<Integer> parts = new ArrayList<>();
        List<Lamp> lit = new ArrayList<>();
        List<Integer> covers = new ArrayList<>();
        for (Lamp lamp : all) {
            int part = model.part(lamp.id());
            if (part < 0) continue;
            if (lamp.id().startsWith(RackBake.NOT_BAKED)) {
                covers.add(part);
            } else if (lamps >= 0 && model.parts[part][lamps].length > 0) {
                parts.add(part);
                lit.add(lamp);
            }
        }
        int n = lit.size();
        lampId = new String[n];
        lampPart = new int[n];
        du = new float[n];
        dv = new float[n];
        for (int i = 0; i < n; i++) {
            lampId[i] = lit.get(i).id();
            lampPart[i] = parts.get(i);
            du[i] = lit.get(i).du();
            dv[i] = lit.get(i).dv();
        }
        coverPart = covers.stream().mapToInt(Integer::intValue).toArray();
    }

    static RackOverlay of(String id) {
        RackOverlay cached = CACHE.get(id);
        if (cached != null) return cached;
        PanelModel panel = PanelModel.get(id);
        if (panel == null) return null;
        return CACHE.computeIfAbsent(id, i -> new RackOverlay(i, panel));
    }

    static void clear() {
        CACHE.clear();
    }
}
