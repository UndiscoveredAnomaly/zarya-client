package dev.mirny.zarya.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class SwitchgearMeta {
    private static final String RESOURCE = "/assets/zarya/panels/switchgear.meta";
    private static SwitchgearMeta cached;

    private final Map<String, float[]> values;

    private SwitchgearMeta(Map<String, float[]> values) {
        this.values = values;
    }

    public static synchronized SwitchgearMeta get() {
        if (cached == null) cached = load();
        return cached;
    }

    public static SwitchgearMeta load() {
        Map<String, float[]> out = new HashMap<>();
        try (InputStream in = SwitchgearMeta.class.getResourceAsStream(RESOURCE)) {
            if (in == null) throw new IllegalStateException("Missing " + RESOURCE);
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\s+");
                float[] v = new float[p.length - 1];
                for (int i = 1; i < p.length; i++) v[i - 1] = Float.parseFloat(p[i]);
                out.put(p[0], v);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + RESOURCE, e);
        }
        return new SwitchgearMeta(out);
    }

    public float[] get(String key) {
        float[] v = values.get(key);
        if (v == null) throw new IllegalStateException("switchgear.meta has no " + key);
        return v;
    }

    public float[] leverTrip() {
        return get("lever_trip");
    }

    public float[] leverReset() {
        return get("lever_reset");
    }

    public float[] needle(int meter) {
        return get("needle_" + meter);
    }
}
