package dev.mirny.zarya.client;

import dev.mirny.zarya.common.ChemGuide;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.util.StringUtil;
import org.lwjgl.glfw.GLFW;

public final class ChemGuideScreen extends VirtualScreen {
    private static final int VW = 1500;
    private static final int VH = 880;
    private static final int BG = 0xFF0A0805;
    private static final int HEADER = 0xFF241A0C;
    private static final int LINE = 0xFFC99A3A;
    private static final int DIM = 0xFF5E4718;
    private static final int SOFT = 0xFFA2833F;
    private static final int TEXT = 0xFFF0E2BF;
    private static final int VALUE = 0xFFFFD27A;
    private static final int CHOSEN = 0xFF2A1F0E;
    private static final int INSET = 0xFF050301;
    private static final int GOOD = 0xFF5CE08A;
    private static final int BAD = 0xFFFF6A58;
    private static final int BAD_LINE = 0xFF7A2A20;
    private static final int[] TONES = {GOOD, BAD, VALUE};
    private static final int BODY = 107;
    private static final int COL2 = 333;
    private static final int COL3 = 753;
    private static final int ROW = 37;
    private static final int ROWS = 20;
    private static final int LIST_Y = BODY + 12;
    private static final int MOST_SEARCH = 24;
    private static final int SCROLL_STEP = 40;
    private static String last = "";

    private final Map<String, ChemGuide.Entry> all = new HashMap<>();
    private final ChemGuide guide;
    private ChemGuide.Entry entry;
    private int tab;
    private String search = "";
    private int scroll;
    private int recipeScroll;
    private int effectScroll;
    private int recipeEnd;
    private int effectEnd;
    private int ticks;

    public ChemGuideScreen(ChemGuide guide) {
        super(VW, VH);
        this.guide = guide;
        for (ChemGuide.Entry e : guide.entries()) all.put(e.id(), e);
        ChemGuide.Entry first = all.get(last);
        if (first == null) first = guide.entries().stream().filter(e -> e.type() == 2).findFirst().orElse(guide.entries().isEmpty() ? null : guide.entries().get(0));
        if (first != null) show(first);
    }

    private void show(ChemGuide.Entry next) {
        entry = next;
        last = next.id();
        tab = next.type();
        recipeScroll = 0;
        effectScroll = 0;
        int at = list().indexOf(next);
        if (at < 0) {
            search = "";
            at = list().indexOf(next);
        }
        if (at < scroll) scroll = at;
        if (at >= scroll + ROWS) scroll = at - ROWS + 1;
    }

    private List<ChemGuide.Entry> list() {
        List<ChemGuide.Entry> out = new ArrayList<>();
        String wanted = search.toLowerCase(Locale.ROOT);
        for (ChemGuide.Entry e : guide.entries()) {
            if (search.isEmpty() ? e.type() == tab : e.name().toLowerCase(Locale.ROOT).contains(wanted)) out.add(e);
        }
        return out;
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    protected void draw() {
        rect(0, 0, VW, VH, BG);
        rect(0, 0, VW, 44, HEADER);
        text("CHEMISTRY RECIPES", 20, 14, 17, LINE);
        rect(0, 43, VW, 2, LINE);
        tabs();
        rect(3, BODY - 1, VW - 6, 1, DIM);
        rect(COL2 - 1, BODY, 1, VH - BODY - 3, DIM);
        rect(COL3 - 1, BODY, 1, VH - BODY - 3, DIM);
        entries();
        if (entry != null) {
            clip(COL2, BODY, COL3 - COL2 - 1, VH - BODY - 3);
            recipe();
            unclip();
            clip(COL3, BODY, VW - COL3 - 3, VH - BODY - 3);
            effects();
            unclip();
        }
        frame(0, 0, VW, VH, 3, LINE);
    }

    private void tabs() {
        int x = 17;
        for (int i = 0; i < ChemGuide.CLASSES.size(); i++) {
            String name = ChemGuide.CLASSES.get(i);
            int w = width(name, 16) + 36;
            int index = i;
            boolean chosen = i == tab && search.isEmpty();
            boolean over = button(x, 56, w, 38, true, () -> {
                tab = index;
                search = "";
                scroll = 0;
            });
            if (chosen || over) rect(x, 56, w, 38, CHOSEN);
            frame(x, 56, w, 38, 1, chosen ? LINE : DIM);
            text(name, x + 18, 67, 16, chosen ? TEXT : SOFT);
            x += w + 8;
        }
        rect(VW - 320, 55, 300, 40, INSET);
        frame(VW - 320, 55, 300, 40, 1, LINE);
        String cursor = ticks / 10 % 2 == 0 ? "_" : "";
        fit(search.isEmpty() ? "SEARCH" : search.toUpperCase(Locale.ROOT) + cursor, VW - 306, 67, 16, search.isEmpty() ? DIM : TEXT, 272);
    }

    private void entries() {
        List<ChemGuide.Entry> list = list();
        scroll = Math.max(0, Math.min(scroll, list.size() - ROWS));
        for (int i = 0; i < ROWS && scroll + i < list.size(); i++) {
            ChemGuide.Entry e = list.get(scroll + i);
            int y = LIST_Y + i * ROW;
            boolean over = button(17, y, COL2 - 35, ROW, true, () -> show(e));
            if (e == entry || over) rect(17, y, COL2 - 35, ROW, CHOSEN);
            if (e == entry) frame(17, y, COL2 - 35, ROW, 1, LINE);
            rect(28, y + 12, 14, 14, 0xFF000000 | e.color());
            int room = COL2 - 80;
            if (!e.recipes().isEmpty() && e.recipes().get(0).heated()) {
                String heat = e.recipes().get(0).kelvin() + " K";
                right(heat, COL2 - 29, y + 12, 14, SOFT);
                room -= width(heat, 14) + 10;
            }
            fit(e.name(), 54, y + 11, 17, TEXT, room);
        }
        if (list.size() > ROWS) {
            int tall = ROWS * ROW;
            rect(COL2 - 10, LIST_Y, 3, tall, INSET);
            rect(COL2 - 10, LIST_Y + tall * scroll / list.size(), 3, tall * ROWS / list.size(), DIM);
        }
        if (list.isEmpty()) text("NO MATCH", 28, LIST_Y + 11, 17, DIM);
    }

    private int heading(String title, int x, int y, int w, boolean bad) {
        fit(title, x, y, 14, bad ? BAD : SOFT, w);
        rect(x, y + 21, w, 1, bad ? BAD_LINE : DIM);
        return y + 30;
    }

    private void part(ChemGuide.Part part, int x, int y, int w, boolean small) {
        ChemGuide.Entry e = all.get(part.id());
        float px = small ? 15 : 18;
        boolean over = e != null && y > BODY && button(x, y - 4, w, small ? 24 : 30, true, () -> show(e));
        text(Integer.toString(part.amount()), x, y, px, small ? SOFT : VALUE);
        int name = x + (small ? 30 : 36);
        rect(name, y + 1, 14, 14, e == null ? DIM : 0xFF000000 | e.color());
        String heat = e != null && !e.recipes().isEmpty() && e.recipes().get(0).heated() ? e.recipes().get(0).kelvin() + " K" : "";
        fit(e == null ? part.id() : e.name(), name + 26, y, px, over ? LINE : small ? SOFT : TEXT, w - (name + 26 - x) - width(heat, 14) - 8);
        right(heat, x + w, y + 2, 14, SOFT);
    }

    private void recipe() {
        int x = COL2 + 22;
        int w = COL3 - COL2 - 45;
        int y = BODY + 22 - recipeScroll;
        rect(x, y + 2, 22, 22, 0xFF000000 | entry.color());
        fit(entry.name(), x + 36, y, 28, TEXT, w - 36);
        y += 40;
        for (String line : wrap(entry.description(), 15, w)) {
            text(line, x, y, 15, SOFT);
            y += 22;
        }
        y += 16;
        if (entry.recipes().isEmpty()) {
            y = heading("SOURCE", x, y, w, false);
            fit(entry.id().equals("water") ? "SINK" : entry.id().equals("welding_fuel") ? "WELDING FUEL TANK" : !entry.source().isEmpty() ? entry.source() : entry.key().isEmpty() ? "NO RECIPE" : "DISPENSER, KEY " + entry.key(), x, y + 4, 22, VALUE, w);
            y += 48;
        }
        for (int i = 0; i < entry.recipes().size(); i++) {
            ChemGuide.Recipe recipe = entry.recipes().get(i);
            y = heading(i == 0 ? "INGREDIENTS" : "OR", x, y, w, false) + 6;
            for (ChemGuide.Part part : recipe.parts()) {
                part(part, x, y, w, false);
                y += 34;
                ChemGuide.Entry e = all.get(part.id());
                if (e == null || e.recipes().isEmpty()) continue;
                for (ChemGuide.Part inner : e.recipes().get(0).parts()) {
                    part(inner, x + 36, y, w - 36, true);
                    y += 25;
                }
                y += 4;
            }
            if (!recipe.catalysts().isEmpty()) {
                y = heading("CATALYST, NOT USED UP", x, y + 4, w, false) + 6;
                for (ChemGuide.Part part : recipe.catalysts()) {
                    part(part, x, y, w, false);
                    y += 34;
                }
            }
            y += 10;
            int half = (w - 20) / 2;
            heading("TEMPERATURE", x, y, half, false);
            text(recipe.kelvin() + " K", x, y + 34, 24, VALUE);
            int below = y + 34;
            if (entry.hazardK() > 0) {
                heading("ABOVE " + entry.hazardK() + " K", x + half + 20, y, half, true);
                for (String line : wrap(entry.hazard(), 24, half)) {
                    text(line, x + half + 20, below, 24, BAD);
                    below += 28;
                }
            }
            y = Math.max(y + 78, below + 16);
        }
        List<String> used = new ArrayList<>();
        for (ChemGuide.Entry e : guide.entries()) {
            if (e.recipes().stream().anyMatch(r -> r.parts().stream().anyMatch(p -> p.id().equals(entry.id())) || r.catalysts().stream().anyMatch(p -> p.id().equals(entry.id())))) used.add(e.name());
        }
        if (!used.isEmpty()) {
            y = heading("USED IN", x, y, w, false) + 2;
            for (String line : wrap(String.join(", ", used), 15, w)) {
                text(line, x, y, 15, TEXT);
                y += 24;
            }
        }
        recipeEnd = y + recipeScroll;
    }

    private void effects() {
        int x = COL3 + 26;
        int w = VW - 29 - x;
        int third = (w - 40) / 3;
        int y = BODY + 18 - effectScroll;
        heading("METABOLISM", x, y, third, false);
        text(number(entry.metabolism()) + " u / s", x, y + 34, 24, VALUE);
        heading("10 U LASTS", x + third + 20, y, third, false);
        text(number(10 / entry.metabolism()) + " s", x + third + 20, y + 34, 24, VALUE);
        y += 80;
        if (entry.sections().isEmpty()) text("NONE", x, heading("EFFECTS", x, y, w, false) + 6, 24, DIM);
        for (ChemGuide.Section section : entry.sections()) {
            y = heading(section.title(), x, y, w, !section.title().equals("EFFECTS")) + 6;
            for (ChemGuide.Line line : section.lines()) {
                int colour = TONES[Math.max(0, Math.min(TONES.length - 1, line.tone()))];
                fit(line.what(), x, y, 18, TEXT, w - 210);
                right(line.value(), x + w - 92, y, 18, colour);
                right(line.perUnit(), x + w, y + 2, 16, SOFT);
                y += 23;
                if (!line.when().isEmpty()) {
                    fit(line.when(), x, y, 14, SOFT, w);
                    y += 18;
                }
                y += 5;
            }
            y += 15;
        }
        effectEnd = y + effectScroll;
    }

    private static String number(double value) {
        double rounded = Math.round(value * 100) / 100.0;
        return rounded == Math.rint(rounded) ? Long.toString((long) rounded) : Double.toString(rounded);
    }

    private static int within(int value, int end) {
        return Math.max(0, Math.min(value, Math.max(0, end - VH + 20)));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double by) {
        int vx = virtualX(x);
        int step = by > 0 ? -1 : 1;
        if (vx < COL2) scroll = Math.max(0, Math.min(scroll + step * 3, list().size() - ROWS));
        else if (vx < COL3) recipeScroll = within(recipeScroll + step * SCROLL_STEP, recipeEnd);
        else effectScroll = within(effectScroll + step * SCROLL_STEP, effectEnd);
        return true;
    }

    private void find(String next) {
        search = next;
        scroll = 0;
        List<ChemGuide.Entry> found = list();
        if (search.isEmpty() || found.isEmpty() || found.contains(entry)) return;
        entry = found.get(0);
        last = entry.id();
        recipeScroll = 0;
        effectScroll = 0;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (!StringUtil.isAllowedChatCharacter(c) || search.length() >= MOST_SEARCH || c == ' ' && search.isEmpty()) return false;
        find(search + c);
        return true;
    }

    private void move(int by) {
        List<ChemGuide.Entry> list = list();
        int at = list.indexOf(entry);
        if (list.isEmpty()) return;
        int next = at < 0 ? 0 : Math.max(0, Math.min(list.size() - 1, at + by));
        String kept = search;
        show(list.get(next));
        search = kept;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!search.isEmpty()) find(search.substring(0, search.length() - 1));
            }
            case GLFW.GLFW_KEY_DOWN -> move(1);
            case GLFW.GLFW_KEY_UP -> move(-1);
            default -> {
                return super.keyPressed(key, scan, modifiers);
            }
        }
        return true;
    }
}
