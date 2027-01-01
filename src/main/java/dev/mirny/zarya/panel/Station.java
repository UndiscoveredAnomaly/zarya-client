package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Annunciator;
import dev.mirny.zarya.common.PlantControl;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public record Station(String id, int height, Plane deck, Plane back, List<Spot> spots, List<Lamp> lamps, List<Tile> tiles, List<Read> reads,
                      List<Light> lights, List<Hover> hovers) {
    public static final float WIDTH = 48;

    public enum Kind { TOGGLE, AUTO, BREAKER, SEL3, SEL4, SEL5, BUTTON, COVER, PAD, NEEDLE }

    public enum Motion { TURN, TILT, PUSH }

    public static final int CLOSE = 1;
    public static final int TRIP = 2;

    public record Plane(float y0, float z0, float sin, float cos, float length) {
        public float x(float a) {
            return WIDTH - a;
        }

        public float y(float b, float h) {
            return y0 + b * sin + h * cos;
        }

        public float z(float b, float h) {
            return z0 + b * cos - h * sin;
        }

        public double[] meet(double[] eye, double[] target) {
            double dx = target[0] - eye[0];
            double dy = target[1] - eye[1];
            double dz = target[2] - eye[2];
            double along = dy * cos - dz * sin;
            if (along > -1e-9) return null;
            double t = ((y0 - eye[1]) * cos - (z0 - eye[2]) * sin) / along;
            if (t <= 0) return null;
            double y = eye[1] + dy * t - y0;
            double z = eye[2] + dz * t - z0;
            double a = WIDTH - eye[0] - dx * t;
            double b = y * sin + z * cos;
            return b < -0.2 || b > length + 0.2 || a < 0 || a > WIDTH ? null : new double[]{a, b, t};
        }
    }

    public record Part(String name, Motion motion, float[] values, float[] pivot) {
        public float at(int position) {
            return values[Math.max(0, Math.min(values.length - 1, position))];
        }
    }

    public record Spot(String id, Kind kind, boolean onDeck, float a, float b, float halfA, float halfB, float scale, List<Part> parts, PlantControl control) {
        public boolean contains(double x, double y) {
            return Math.abs(x - a) <= halfA && Math.abs(y - b) <= halfB;
        }

        public int position(int value) {
            return switch (kind) {
                case SEL5 -> value + 2;
                case SEL3 -> value + 1;
                default -> value;
            };
        }

        public int turned(int value, int side) {
            return position(value) + 2 * side;
        }

        public int value(int position) {
            return switch (kind) {
                case SEL5 -> position - 2;
                case SEL3 -> position - 1;
                default -> position;
            };
        }
    }

    public record Lamp(PlantControl control, Colour colour, boolean onDeck, float a0, float a1, float b0, float b1, float h) {
    }

    public record Tile(Annunciator alarm, float a0, float a1, float b0, float b1, float h) {
    }

    public record Read(String value, String style, String format, boolean onDeck, float a, float b, float size, float h, float widest,
                       float lo, float hi, float bar0, float bar1, float barB0, float barB1) {
        public boolean bar() {
            return style.equals("bar");
        }

        public boolean led() {
            return style.equals("led");
        }
    }

    public record Light(String name, Colour colour, boolean onDeck, float a0, float a1, float b0, float b1, float h) {
    }

    public record Hover(String value, boolean onDeck, float a0, float a1, float b0, float b1) {
    }

    public enum Colour { RED, GREEN, AMBER }

    public record Touch(int spot, float a, float b) {
    }

    public Plane plane(boolean onDeck) {
        return onDeck ? deck : back;
    }

    public String pointed(double[] eye, double[] target) {
        Touch touch = touch(eye, target);
        if (touch == null) return null;
        if (touch.spot() >= 0) return spots.get(touch.spot()).id();
        double[] d = deck.meet(eye, target);
        double[] k = back.meet(eye, target);
        boolean onDeck = d != null && (k == null || d[2] < k[2]);
        for (Hover h : hovers) {
            if (h.onDeck == onDeck && touch.a() >= h.a0 && touch.a() <= h.a1 && touch.b() >= h.b0 && touch.b() <= h.b1) return h.value;
        }
        return null;
    }

    public Touch touch(double[] eye, double[] target) {
        double[] d = deck.meet(eye, target);
        double[] k = back.meet(eye, target);
        boolean onDeck = d != null && (k == null || d[2] < k[2]);
        double[] p = onDeck ? d : k;
        if (p == null) return null;
        int best = -1;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < spots.size(); i++) {
            Spot s = spots.get(i);
            if (s.onDeck != onDeck || s.kind == Kind.NEEDLE || !s.contains(p[0], p[1])) continue;
            double away = Math.hypot(p[0] - s.a, p[1] - s.b) * (s.kind == Kind.COVER ? 10 : 1);
            if (away < nearest) {
                nearest = away;
                best = i;
            }
        }
        return new Touch(best, (float) p[0], (float) p[1]);
    }

    public int indexOf(String spot) {
        for (int i = 0; i < spots.size(); i++) if (spots.get(i).id.equals(spot)) return i;
        return -1;
    }

    public double top(double z) {
        if (z < deck.z0) return deck.y0;
        if (z < back.z0) return deck.y0 + (z - deck.z0) * deck.sin / deck.cos;
        return Math.min(height - 0.25, back.y0 + (z - back.z0) * back.sin / back.cos);
    }

    static Station load(String id) {
        String path = "/assets/zarya/panels/" + id + ".station";
        int height = 24;
        Plane deck = null;
        Plane back = null;
        List<Spot> spots = new ArrayList<>();
        List<Lamp> lamps = new ArrayList<>();
        List<Tile> tiles = new ArrayList<>();
        List<Read> reads = new ArrayList<>();
        List<Light> lights = new ArrayList<>();
        List<Hover> hovers = new ArrayList<>();
        try (InputStream in = Station.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing panel description " + path);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                String[] f = line.split("\t");
                switch (f[0]) {
                    case "size" -> height = Integer.parseInt(f[1]);
                    case "plane" -> {
                        Plane p = new Plane(num(f, 2), num(f, 3), num(f, 4), num(f, 5), num(f, 6));
                        if (f[1].equals("deck")) deck = p;
                        else back = p;
                    }
                    case "control" -> spots.add(spot(f));
                    case "lamp" -> lamps.add(new Lamp(PlantControl.byId(f[1]), colour(f[2]), f[3].equals("deck"), num(f, 4), num(f, 5), num(f, 6), num(f, 7), num(f, 8)));
                    case "tile" -> {
                        Annunciator a = Annunciator.byText(f[1]);
                        if (a == null) throw new IllegalStateException("No such annunciator: " + f[1]);
                        tiles.add(new Tile(a, num(f, 4), num(f, 5), num(f, 6), num(f, 7), num(f, 8)));
                    }
                    case "read" -> reads.add(new Read(f[1], f[2], f[3], f[4].equals("deck"), num(f, 5), num(f, 6), num(f, 7), num(f, 8), num(f, 9), num(f, 10), num(f, 11),
                            num(f, 12), num(f, 13), f.length > 14 ? num(f, 14) : 0, f.length > 15 ? num(f, 15) : 0));
                    case "hover" -> hovers.add(new Hover(f[1], f[2].equals("deck"), num(f, 3), num(f, 4), num(f, 5), num(f, 6)));
                    case "light" -> lights.add(new Light(f[1], colour(f[2]), f[3].equals("deck"), num(f, 4), num(f, 5), num(f, 6), num(f, 7), num(f, 8)));
                    default -> {
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
        return new Station(id, height, deck, back, List.copyOf(spots), List.copyOf(lamps), List.copyOf(tiles), List.copyOf(reads), List.copyOf(lights), List.copyOf(hovers));
    }

    private static Spot spot(String[] f) {
        List<Part> parts = new ArrayList<>();
        if (!f[9].equals("-")) {
            for (String s : f[9].split(";")) {
                String[] p = s.split(":");
                parts.add(new Part(p[0], Motion.valueOf(p[1].toUpperCase(java.util.Locale.ROOT)), floats(p[2]), floats(p[3])));
            }
        }
        return new Spot(f[1], Kind.valueOf(f[2].toUpperCase(java.util.Locale.ROOT)), f[3].equals("deck"), num(f, 4), num(f, 5), num(f, 6), num(f, 7), num(f, 8),
                List.copyOf(parts), PlantControl.byId(f[1]));
    }

    private static float num(String[] f, int i) {
        return Float.parseFloat(f[i]);
    }

    private static float[] floats(String s) {
        String[] p = s.split(",");
        float[] out = new float[p.length];
        for (int i = 0; i < p.length; i++) out[i] = Float.parseFloat(p[i]);
        return out;
    }

    private static Colour colour(String s) {
        return Colour.valueOf(s.toUpperCase(java.util.Locale.ROOT));
    }
}
