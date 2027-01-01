package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ChemScreen {
    public static final int WIDTH = 248;
    public static final int HEIGHT = 128;
    public static final double LEFT = 26.55;
    public static final double TOP = 30.4;
    public static final double WIDE = 10.85;
    public static final double TALL = 5.6;
    public static final double PLANE = 3.85;
    public static final int BUFFER = 100;
    public static final int MOST_COUNT = 50;
    public static final int MOST_SHELL = 30;
    public static final int SHELL = 3;
    public static final int NAME_LIMIT = 42;
    public static final int ROWS = 6;
    public static final List<ChemVessel> KINDS = List.of(ChemVessel.PILL, ChemVessel.PATCH, ChemVessel.AUTOINJECTOR, ChemVessel.VIAL, ChemVessel.BOTTLE);
    public static final List<String> AMOUNTS = List.of("1", "5", "10", "custom", "all");
    public static final double USUAL_CUSTOM = 15;
    public static final String TAB = "tab:";
    public static final String KIND = "kind:";
    public static final String STYLE = "style:";
    public static final String TYPE = "type:";
    public static final String AMOUNT = "amount:";
    public static final String FROM_BEAKER = "move:beaker:";
    public static final String FROM_BUFFER = "move:buffer:";
    public static final String PAGE = "page:";

    private static final List<String> KIND_NAMES = List.of("PILL", "PATCH", "INJECTOR", "VIAL", "BOTTLE");

    public record Chemical(String id, String name, int color, double amount) {
    }

    public record Info(String name, int color, String description, double rate, double overdose) {
    }

    public record State(boolean packing, List<Chemical> beaker, int beakerCapacity, List<Chemical> buffer, int beakerPage, int bufferPage,
                        String amount, double custom, boolean destroy, boolean info, Info shown, int kind, int style, int count, double cap,
                        double each, int shell, String name, int printing, int done, int tray, String readout) {
    }

    public enum Kind {
        BUTTON, LABEL, RIGHT, CENTER, PARAGRAPH, BOX, ICON
    }

    public enum Tone {
        NORMAL, ON, OFF, BAD, ROW, BRIGHT, DIM
    }

    public record Widget(Kind kind, String key, String field, float x, float y, float w, float h, String text, Tone tone, String icon, int color) {
        public boolean holds(float px, float py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private final List<Widget> out = new ArrayList<>();

    private ChemScreen() {
    }

    public static String amount(double value) {
        double hundredths = Math.round(value * 100) / 100.0;
        return hundredths == Math.rint(hundredths) ? Long.toString((long) hundredths) : Double.toString(hundredths);
    }

    public static double total(List<Chemical> chemicals) {
        double sum = 0;
        for (Chemical chemical : chemicals) sum += chemical.amount();
        return sum;
    }

    public static int mixed(List<Chemical> chemicals) {
        double total = total(chemicals);
        if (total <= 0) return 0x808080;
        double red = 0;
        double green = 0;
        double blue = 0;
        for (Chemical chemical : chemicals) {
            double share = chemical.amount() / total;
            red += (chemical.color() >> 16 & 255) * share;
            green += (chemical.color() >> 8 & 255) * share;
            blue += (chemical.color() & 255) * share;
        }
        return (int) Math.round(red) << 16 | (int) Math.round(green) << 8 | (int) Math.round(blue);
    }

    public static ChemVessel vessel(int kind, int style) {
        ChemVessel vessel = KINDS.get(Math.max(0, Math.min(KINDS.size() - 1, kind)));
        return vessel == ChemVessel.VIAL && style >= ChemStyles.VIAL_NAMES.size() ? ChemVessel.VIAL_LARGE : vessel;
    }

    public static int styles(int kind) {
        ChemVessel vessel = KINDS.get(kind);
        if (vessel == ChemVessel.VIAL) return ChemStyles.VIAL_NAMES.size() * 2;
        return Math.max(1, ChemStyles.of(vessel).size());
    }

    public static float[] pixel(double[] origin, double[] direction) {
        if (direction[2] <= 1e-9) return null;
        double t = (PLANE - origin[2]) / direction[2];
        if (t <= 0) return null;
        float x = (float) ((LEFT - origin[0] - direction[0] * t) / WIDE * WIDTH);
        float y = (float) ((TOP - origin[1] - direction[1] * t) / TALL * HEIGHT);
        return x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT ? null : new float[]{x, y};
    }

    public static String keyAt(State state, float x, float y) {
        String found = null;
        for (Widget widget : layout(state)) if (widget.key() != null && widget.holds(x, y)) found = widget.key();
        return found;
    }

    public static List<Widget> layout(State state) {
        ChemScreen screen = new ChemScreen();
        screen.header(state);
        if (state.packing()) screen.packaging(state);
        else if (state.info() && state.shown() != null) screen.details(state.shown());
        else screen.transfer(state);
        return screen.out;
    }

    private void add(Kind kind, String key, String field, float x, float y, float w, float h, String text, Tone tone, String icon, int color) {
        out.add(new Widget(kind, key, field, x, y, w, h, text, tone, icon, color));
    }

    private void button(String key, float x, float y, float w, float h, String text, boolean on) {
        add(Kind.BUTTON, key, null, x, y, w, h, text, on ? Tone.ON : Tone.NORMAL, null, 0);
    }

    private void typed(String field, String key, float x, float y, float w, float h, String text, boolean on) {
        add(Kind.BUTTON, key, field, x, y, w, h, text, on ? Tone.ON : Tone.NORMAL, null, 0);
    }

    private void words(Kind kind, float x, float y, float w, String text, Tone tone) {
        add(kind, null, null, x, y, w, 9, text, tone, null, 0);
    }

    private void line(float x, float y, float w, float h) {
        add(Kind.BOX, null, null, x, y, w, h, "", Tone.DIM, null, -1);
    }

    private void swatch(float x, float y, float w, float h, int color) {
        add(Kind.BOX, null, null, x, y, w, h, "", Tone.NORMAL, null, color & 0xFFFFFF);
    }

    private void icon(float x, float y, float size, String texture, int color) {
        add(Kind.ICON, null, null, x, y, size, size, "", Tone.NORMAL, texture, color);
    }

    private void header(State state) {
        button(TAB + "buffer", 2, 1, 94, 13, "BEAKER/BUFFER", !state.packing());
        button(TAB + "pack", 98, 1, 84, 13, "PACKAGING", state.packing());
        words(Kind.RIGHT, 190, 3, 56, state.printing() > 0 ? "PRESS " + state.done() + "/" + state.printing() : "TRAY " + state.tray(),
                state.printing() > 0 ? Tone.BRIGHT : Tone.DIM);
        line(0, 15, WIDTH, 1);
    }

    private void transfer(State state) {
        words(Kind.LABEL, 4, 18, 116, state.beakerCapacity() <= 0 ? "NO BEAKER" : "BEAKER " + amount(total(state.beaker())) + "/" + state.beakerCapacity(), Tone.BRIGHT);
        words(Kind.LABEL, 128, 18, 116, "BUFFER " + amount(total(state.buffer())) + "/" + BUFFER, Tone.BRIGHT);
        line(2, 28, 244, 1);
        line(123, 28, 1, 68);
        column(state.beaker(), state.beakerPage(), 3, FROM_BEAKER, "beaker");
        column(state.buffer(), state.bufferPage(), 127, FROM_BUFFER, "buffer");
        line(2, 96, 244, 1);
        for (int i = 0; i < 3; i++) button(AMOUNT + AMOUNTS.get(i), 3 + i * 28, 99, 26, 13, AMOUNTS.get(i), state.amount().equals(AMOUNTS.get(i)));
        typed("amount", AMOUNT + "custom", 87, 99, 44, 13, amount(state.custom()), state.amount().equals("custom"));
        button(AMOUNT + "all", 133, 99, 34, 13, "ALL", state.amount().equals("all"));
        button("allin", 183, 99, 62, 13, "ALL IN", false);
        add(Kind.BUTTON, "destroy", null, 3, 114, 120, 13, state.destroy() ? "RETURN: DESTROY" : "RETURN: MOVE", state.destroy() ? Tone.BAD : Tone.NORMAL, null, 0);
        button("info", 127, 114, 58, 13, "INFO", state.info());
        button("eject", 187, 114, 58, 13, "EJECT", false);
    }

    private void column(List<Chemical> chemicals, int page, float x, String prefix, String side) {
        boolean paged = chemicals.size() > ROWS;
        int rows = paged ? ROWS - 1 : ROWS;
        int pages = paged ? (chemicals.size() + rows - 1) / rows : 1;
        int from = Math.floorMod(page, pages) * rows;
        for (int i = 0; i < rows && from + i < chemicals.size(); i++) {
            Chemical chemical = chemicals.get(from + i);
            float y = 30 + i * 11;
            add(Kind.BUTTON, prefix + chemical.id(), null, x, y, 118, 11, "", Tone.ROW, null, 0);
            swatch(x + 2, y + 1, 4, 9, chemical.color());
            words(Kind.LABEL, x + 9, y + 2, 76, chemical.name(), Tone.NORMAL);
            words(Kind.RIGHT, x + 83, y + 2, 33, amount(chemical.amount()), Tone.NORMAL);
        }
        if (paged) button(PAGE + side, x, 30 + rows * 11, 118, 11, "MORE " + (Math.floorMod(page, pages) + 1) + "/" + pages, false);
    }

    private void details(Info info) {
        words(Kind.LABEL, 6, 20, 190, info.name(), Tone.BRIGHT);
        swatch(208, 18, 34, 13, info.color());
        line(6, 34, 236, 1);
        add(Kind.PARAGRAPH, null, null, 6, 40, 236, 33, info.description(), Tone.NORMAL, null, 0);
        line(6, 74, 236, 1);
        words(Kind.LABEL, 6, 79, 236, "RATE      " + amount(info.rate()) + " U/S", Tone.NORMAL);
        words(Kind.LABEL, 6, 92, 236, "OVERDOSE  " + (info.overdose() > 0 ? amount(info.overdose()) + " U" : "NONE"), Tone.NORMAL);
        button("back", 6, 108, 70, 17, "BACK", false);
    }

    private void packaging(State state) {
        for (int i = 0; i < KINDS.size(); i++) button(KIND + i, 2 + i * 49, 18, 48, 13, KIND_NAMES.get(i), state.kind() == i);
        line(2, 33, 244, 1);
        styles(state);
        line(2, 71, 244, 1);
        boolean pill = KINDS.get(state.kind()) == ChemVessel.PILL;
        words(Kind.LABEL, 4, 76, 24, "NAME", Tone.DIM);
        typed("name", TYPE + "name", 30, 74, pill ? 122 : 216, 13, state.name().isEmpty() ? "-" : state.name(), false);
        if (pill) number(157, 74, "SHELL", 31, "shell", state.shell() + " S", 30);
        number(4, 90, "COUNT", 30, "count", Integer.toString(state.count()), 34);
        number(105, 90, "EACH", 24, "each", amount(state.each()) + " U", 42);
        add(Kind.BUTTON, state.cap() > 0 ? "auto" : null, null, 200, 90, 46, 13, state.cap() > 0 ? "MAX " + amount(state.cap()) : "AUTO",
                state.cap() > 0 ? Tone.NORMAL : Tone.OFF, null, 0);
        if (state.printing() > 0) {
            add(Kind.BUTTON, null, null, 2, 107, 196, 19, "", Tone.OFF, null, 0);
            swatch(3, 108, 194F * state.done() / state.printing(), 17, 0x2C7D4A);
            words(Kind.CENTER, 2, 112, 196, "PRINTING " + state.done() + " / " + state.printing(), Tone.BRIGHT);
            add(Kind.BUTTON, "stop", null, 200, 107, 46, 19, "STOP", Tone.BAD, null, 0);
        } else {
            boolean ready = state.each() > 0;
            add(Kind.BUTTON, ready ? "print" : null, null, 2, 107, 244, 19,
                    ready ? "PRINT " + state.count() + " X " + amount(state.each()) + " U" : "BUFFER EMPTY", ready ? Tone.NORMAL : Tone.OFF, null, 0);
        }
    }

    private void number(float x, float y, String title, float titleWidth, String field, String value, float width) {
        words(Kind.LABEL, x, y + 2, titleWidth, title, Tone.DIM);
        button(field + "-", x + titleWidth, y, 13, 13, "-", false);
        typed(field, TYPE + field, x + titleWidth + 14, y, width, 13, value, false);
        button(field + "+", x + titleWidth + 15 + width, y, 13, 13, "+", false);
    }

    private void styles(State state) {
        ChemVessel vessel = KINDS.get(state.kind());
        int tint = state.buffer().isEmpty() ? -1 : mixed(state.buffer());
        if (vessel == ChemVessel.VIAL) {
            vials(state, tint);
        } else if (vessel == ChemVessel.BOTTLE) {
            icon(90, 30, 44, "bottle", -1);
            words(Kind.LABEL, 140, 49, 60, vessel.capacity + " U", Tone.DIM);
        } else {
            boolean pens = vessel == ChemVessel.AUTOINJECTOR;
            List<String> names = ChemStyles.of(vessel);
            float w = pens ? 35 : 20;
            float h = pens ? 34 : 17;
            int per = pens ? 7 : 12;
            float size = pens ? 32 : vessel == ChemVessel.PILL ? 26 : 19;
            for (int i = 0; i < names.size(); i++) {
                float x = (WIDTH - per * w) / 2 + i % per * w;
                float y = 35 + i / per * h;
                button(STYLE + i, x, y, w, h, "", state.style() == i);
                icon(x + (w - size) / 2, y + (h - size) / 2, size, names.get(i), -1);
                if (pens && tint >= 0) icon(x + (w - size) / 2, y + (h - size) / 2, size, "pen_tank", tint);
            }
        }
    }

    private void vials(State state, int tint) {
        int each = ChemStyles.VIAL_NAMES.size();
        for (int row = 0; row < 2; row++) {
            String size = row == 0 ? "vial_" : "vial_large_";
            float y = 35 + row * 18;
            words(Kind.LABEL, 2, y + 5, 20, (row == 0 ? ChemVessel.VIAL : ChemVessel.VIAL_LARGE).capacity + "U", Tone.DIM);
            for (int i = 0; i < each; i++) {
                float x = 23 + i * 28;
                button(STYLE + (row * each + i), x, y, 27, 18, "", state.style() == row * each + i);
                if (tint >= 0) icon(x - 2.5F, y - 7, 32, size + "fill_50", tint);
                icon(x - 2.5F, y - 7, 32, size + ChemStyles.VIAL_NAMES.get(i), -1);
            }
        }
    }

    public static String defaultName(String chemical, ChemVessel vessel, String container, double each) {
        if (chemical.isEmpty()) return "";
        String name = chemical + " " + container.toLowerCase(Locale.ROOT);
        return vessel == ChemVessel.PILL || vessel == ChemVessel.PATCH || vessel == ChemVessel.AUTOINJECTOR ? name + " (" + amount(each) + "u)" : name;
    }
}
