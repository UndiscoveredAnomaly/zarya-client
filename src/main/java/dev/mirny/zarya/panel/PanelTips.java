package dev.mirny.zarya.panel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class PanelTips {
    private static final String PATH = "/assets/zarya/panels/tooltips.tsv";
    private static Map<String, Tip> tips;

    public record Tip(String title, String text) {
    }

    private PanelTips() {
    }

    public static Tip of(String control) {
        return all().get(control);
    }

    static synchronized Map<String, Tip> all() {
        if (tips != null) return tips;
        Map<String, Tip> out = new HashMap<>();
        try (InputStream in = PanelTips.class.getResourceAsStream(PATH)) {
            if (in == null) throw new IllegalStateException("Missing " + PATH);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                String[] f = line.split("\t");
                if (f.length == 3) out.put(f[0], new Tip(f[1], f[2]));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + PATH, e);
        }
        tips = Map.copyOf(out);
        return tips;
    }
}
