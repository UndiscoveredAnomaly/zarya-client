package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.BodyVitals;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class VitalsReader {
    private static final List<String> SEVERITIES = List.of("moderate", "severe", "critical");
    private static final int COUNTS_FOR_HEALTH = 4;

    private VitalsReader() {
    }

    private static int index(List<String> names, String wanted, String what) {
        int at = wanted == null ? -1 : names.indexOf(wanted.toLowerCase(java.util.Locale.ROOT));
        if (at < 0) throw new IllegalArgumentException("Unknown " + what + " \"" + wanted + "\". Use one of: " + String.join(", ", names));
        return at;
    }

    static double damage(BodyVitals v, String kind) {
        if (kind != null) return v.totals().get(index(BodyVitals.KINDS, kind, "damage"));
        double sum = 0;
        for (int i = 0; i < COUNTS_FOR_HEALTH; i++) sum += v.totals().get(i);
        return sum;
    }

    static double part(BodyVitals v, String part, String kind) {
        int at = index(BodyVitals.PARTS, part, "body part");
        if (kind == null) return v.brute().get(at) + v.burn().get(at);
        return index(List.of("brute", "burn"), kind, "damage") == 0 ? v.brute().get(at) : v.burn().get(at);
    }

    static double organ(BodyVitals v, String organ) {
        return v.organs().get(index(BodyVitals.ORGANS, organ, "organ"));
    }

    static List<Map<String, Object>> wounds(BodyVitals v, String part) {
        if (part != null) index(BodyVitals.PARTS, part, "body part");
        List<Map<String, Object>> out = new ArrayList<>();
        for (BodyVitals.Wound w : v.wounds()) {
            if (part != null && !w.part().equalsIgnoreCase(part)) continue;
            Map<String, Object> wound = new LinkedHashMap<>();
            wound.put("part", w.part());
            wound.put("type", w.type());
            wound.put("severity", SEVERITIES.get(Math.max(0, Math.min(SEVERITIES.size(), w.level()) - 1)));
            wound.put("level", w.level());
            out.add(wound);
        }
        return out;
    }
}
