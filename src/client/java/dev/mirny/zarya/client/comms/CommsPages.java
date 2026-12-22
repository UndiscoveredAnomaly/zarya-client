package dev.mirny.zarya.client.comms;

import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.comms.BannerTiming;
import dev.mirny.zarya.comms.CommsConsoleKind;
import dev.mirny.zarya.comms.CommsScreenState;
import dev.mirny.zarya.comms.CommsSection;
import dev.mirny.zarya.comms.CommsView;
import dev.mirny.zarya.common.AlertCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CommsPages {
    public static final int W = 224;
    public static final int H = 103;

    public static final int BG = 0xFF0A0805;
    public static final int PAN = 0xFF16110A;
    public static final int HDR = 0xFF241A0C;
    public static final int LINE = 0xFFC99A3A;
    public static final int DIM = 0xFF5E4718;
    public static final int DIM2 = 0xFFA2833F;
    public static final int TX = 0xFFF0E2BF;
    public static final int FBG = 0xFF050301;
    public static final int GOOD = 0xFF5CE08A;
    public static final int BAD = 0xFFFF3B30;
    public static final int HOVER = 0xFF3A2A10;

    private static final AlertCode[] CODES = {AlertCode.GREEN, AlertCode.BLUE, AlertCode.AMBER, AlertCode.RED};

    public enum Page { MAIN, LOCKDOWN, LIST }

    public enum Modal { NONE, CONFIRM, ANNOUNCE, CENTCOM, EVAC, NAME, TITLE, AGE }

    public static final class Model {
        public CommsConsoleKind kind = CommsConsoleKind.BRIDGE;
        public CommsView view = CommsView.EMPTY;
        public Page page = Page.MAIN;
        public Modal modal = Modal.NONE;
        public AlertCode confirm = AlertCode.GREEN;
        public int scroll;
        public String text = "";
        public IdCardData auth;
        public IdCardData target;
        public dev.mirny.zarya.access.IdTier targetTier = dev.mirny.zarya.access.IdTier.NORMAL;
        public int tab = 1;
        public int region;
        public boolean dropdown;
        public int selTrim = -1;
        public String holder = "";
        public String job = "";
        public int listLines;
        public int reqScrollCat;
        public int reqScrollOrd;
    }

    private CommsPages() {
    }

    static void text(Canvas c, String s, float x, float y, float scale, int col) {
        c.text(s, x, y, scale, col);
    }

    static void centred(Canvas c, String s, float cx, float y, float scale, int col) {
        c.text(s, cx - c.textWidth(s, scale) / 2, y, scale, col);
    }

    public static void outline(Canvas c, float x, float y, float w, float h, int col) {
        c.rect(x, y, w, 1, col);
        c.rect(x, y + h - 1, w, 1, col);
        c.rect(x, y, 1, h, col);
        c.rect(x + w - 1, y, 1, h, col);
    }

    static boolean button(Canvas c, CommsUi ui, String id, float x, float y, float w, float h, String label, float scale,
                                  int border, int fg, int fill, boolean enabled, String tip) {
        boolean over = ui != null && ui.hover(x, y, w, h);
        int bg = fill != 0 ? fill : over && enabled ? HOVER : HDR;
        c.rect(x, y, w, h, bg);
        outline(c, x, y, w, h, enabled ? border : DIM);
        int ink = enabled ? fg : DIM2;
        String shown = over && !enabled && tip != null ? tip.toUpperCase(Locale.ROOT) : label;
        float fit = scale;
        while (c.textWidth(shown, fit) > w - 4 && fit > 0.3F) fit -= 0.05F;
        centred(c, shown, x + w / 2, y + (h - 8 * fit) / 2 + 0.5F, fit, ink);
        if (ui != null && enabled) ui.add(id, x, y, w, h);
        return over;
    }

    static void frame(Canvas c, Model m, String suffix) {
        c.rect(0, 0, W, H, BG);
        c.rect(0, 0, W, 11, HDR);
        c.rect(0, 11, W, 1, LINE);
        text(c, m.kind.title() + suffix, 5, 2.5F, 0.8F, LINE);
        String who = m.holder.isEmpty() ? "" : (m.holder + ", " + m.job).toUpperCase(Locale.ROOT);
        float scale = 0.6F;
        while (c.textWidth(who, scale) > 120 && scale > 0.3F) scale -= 0.05F;
        c.text(who, W - 5 - c.textWidth(who, scale), 3.2F, scale, DIM2);
        outline(c, 0, 0, W, H, LINE);
    }

    private static void header(Canvas c, String label, float y) {
        c.rect(6, y, W - 12, 8, HDR);
        text(c, label, 9, y + 1.4F, 0.6F, DIM2);
    }

    public static String clock(int ticks) {
        int s = (ticks + 19) / 20;
        return (s / 60) + ":" + String.format(Locale.ROOT, "%02d", s % 60);
    }

    public static void online(Canvas c, CommsUi ui, Model m) {
        if (ui != null) ui.begin();
        if (m.kind.identity()) {
            IdPages.online(c, ui, m);
            return;
        }
        if (m.kind.requisitions()) {
            RequisitionPages.online(c, ui, m);
            return;
        }
        if (m.modal != Modal.NONE) {
            if (m.kind.bridge()) frame(c, m, "");
            else deptHeader(c, m);
            modal(c, ui, m);
            return;
        }
        switch (m.page) {
            case MAIN -> main(c, ui, m);
            case LOCKDOWN -> lockdown(c, ui, m);
            case LIST -> list(c, ui, m);
        }
    }

    private static void main(Canvas c, CommsUi ui, Model m) {
        if (!m.kind.bridge()) {
            department(c, ui, m);
            return;
        }
        frame(c, m, "");
        CommsView v = m.view;
        AlertCode current = AlertCode.values()[Math.min(v.alert(), AlertCode.values().length - 1)];
        header(c, "ALERT CODE", 14);
        c.rect(6, 25, 50, 9, current.rgb() | 0xFF000000);
        centred(c, current.word(), 31, 26.4F, 0.75F, textOn(current));
        text(c, "CURRENT", 60, 26.6F, 0.6F, DIM2);
        if (!v.alertBy().isEmpty()) {
            String by = "SET BY " + v.alertBy().toUpperCase(Locale.ROOT);
            c.text(by, W - 7 - c.textWidth(by, 0.6F), 26.6F, 0.6F, DIM2);
        }
        boolean cooling = v.cooldown() > 0;
        String wait = cooling ? "Ready in " + clock(v.cooldown()) : null;
        if (!v.director()) {
            header(c, "FUNCTIONS", 38);
            if (v.head()) {
                button(c, ui, "announce", 6, 49, W - 12, 13, "PRIORITY ANNOUNCEMENT", 0.85F, LINE, TX, 0, !cooling, wait);
                evacButton(c, ui, v, 6, 65, W - 12, 13);
                button(c, ui, "list", 6, 81, W - 12, 13, "MESSAGE LIST", 0.85F, LINE, TX, 0, true, null);
                return;
            }
            button(c, ui, "announce", 6, 49, W - 12, 17, "PRIORITY ANNOUNCEMENT", 0.9F, LINE, TX, 0, !cooling, wait);
            button(c, ui, "list", 6, 70, W - 12, 17, "MESSAGE LIST", 0.9F, LINE, TX, 0, true, null);
            return;
        }
        for (int i = 0; i < CODES.length; i++) {
            AlertCode code = CODES[i];
            float x = 6 + i * 54;
            boolean isCurrent = code == current;
            boolean enabled = !cooling && !isCurrent;
            int col = 0xFF000000 | code.rgb();
            button(c, ui, "code:" + i, x, 37, 52, 14, code.word(), 0.85F, col, isCurrent ? textOn(code) : col, isCurrent ? col : 0,
                    enabled, wait);
        }
        header(c, "FUNCTIONS", 54);
        button(c, ui, "announce", 6, 64, 105, 10, "PRIORITY ANNOUNCEMENT", 0.7F, LINE, TX, 0, !cooling, wait);
        button(c, ui, "lockdown", 113, 64, 105, 10, "LOCKDOWN", 0.7F, LINE, TX, 0, true, null);
        button(c, ui, "centcom", 6, 76, 105, 10, "MESSAGE CENTCOM", 0.7F, LINE, TX, 0, true, null);
        button(c, ui, "list", 113, 76, 105, 10, "MESSAGE LIST", 0.7F, LINE, TX, 0, true, null);
        evacButton(c, ui, v, 6, 88, W - 12, 10);
    }

    private static void evacButton(Canvas c, CommsUi ui, CommsView v, float x, float y, float w, float h) {
        boolean available = v.evacState() == CommsView.EVAC_AVAILABLE || v.evacState() == CommsView.EVAC_CALLED;
        String train = dev.mirny.zarya.ClientState.get().evacTransfer() ? "CREW TRANSFER" : "EVACUATION";
        String label = switch (v.evacState()) {
            case CommsView.EVAC_CALLED -> "RECALL " + train;
            case CommsView.EVAC_LOCKED -> "RECALL CLOSED";
            case CommsView.EVAC_DEPARTED -> train + " DEPARTED";
            case CommsView.EVAC_DISABLED -> "EVACUATION DISABLED";
            default -> "CALL EVACUATION  (" + v.evacMinutes() + " MIN)";
        };
        button(c, ui, "evac", x, y, w, h, label, 0.75F, available ? BAD : LINE, available ? BAD : TX, 0, available, null);
    }

    private static void department(Canvas c, CommsUi ui, Model m) {
        deptHeader(c, m);
        boolean cooling = m.view.cooldown() > 0;
        panel(c, ui, "announce", 6, 24, 105, 52, "PRIORITY", "ANNOUNCEMENT", !cooling, cooling ? "READY IN " + clock(m.view.cooldown()) : "");
        panel(c, ui, "centcom", 113, 24, 105, 52, "MESSAGE", "CENTCOM", true, "");
        AlertCode current = AlertCode.values()[Math.min(m.view.alert(), AlertCode.values().length - 1)];
        c.rect(6, 82, W - 12, 15, PAN);
        outline(c, 6, 82, W - 12, 15, DIM);
        text(c, "ALERT CODE", 11, 87, 0.65F, DIM2);
        c.rect(70, 85, 44, 9, current.rgb() | 0xFF000000);
        centred(c, current.word(), 92, 86.4F, 0.7F, textOn(current));
        if (!m.view.alertBy().isEmpty()) {
            String by = "SET BY " + m.view.alertBy().toUpperCase(Locale.ROOT);
            c.text(by, W - 11 - c.textWidth(by, 0.6F), 87, 0.6F, DIM2);
        }
    }

    static void deptHeader(Canvas c, Model m) {
        c.rect(0, 0, W, H, BG);
        c.rect(0, 0, W, 16, HDR);
        c.rect(0, 16, W, 2, LINE);
        text(c, m.kind.title(), 7, 4, 1.0F, LINE);
        String who = m.holder.isEmpty() ? "" : (m.holder + ", " + m.job).toUpperCase(Locale.ROOT);
        float scale = 0.6F;
        while (c.textWidth(who, scale) > 110 && scale > 0.3F) scale -= 0.05F;
        c.text(who, W - 7 - c.textWidth(who, scale), 6, scale, DIM2);
    }

    private static void panel(Canvas c, CommsUi ui, String id, float x, float y, float w, float h, String top, String bottom,
                              boolean enabled, String note) {
        boolean over = enabled && ui != null && ui.hover(x, y, w, h);
        c.rect(x, y, w, h, over ? HOVER : PAN);
        outline(c, x, y, w, h, enabled ? LINE : DIM);
        c.rect(x, y, w, 4, enabled ? LINE : DIM);
        int ink = enabled ? TX : DIM2;
        centred(c, top, x + w / 2, y + 14, 1.0F, ink);
        centred(c, bottom, x + w / 2, y + 25, 1.0F, ink);
        if (!note.isEmpty()) centred(c, note, x + w / 2, y + 40, 0.65F, DIM2);
        if (ui != null && enabled) ui.add(id, x, y, w, h);
    }

    static int textOn(AlertCode code) {
        return switch (code) {
            case RED, DELTA, EPSILON, OMEGA -> 0xFFFFFFFF;
            default -> 0xFF101010;
        };
    }

    private static void lockdown(Canvas c, CommsUi ui, Model m) {
        frame(c, m, "  /  LOCKDOWN");
        button(c, ui, "back", W - 36, 16, 30, 9, "BACK", 0.65F, LINE, TX, 0, true, null);
        CommsSection[] sections = CommsSection.values();
        for (int i = 0; i < sections.length; i++) {
            int col = i < 4 ? 0 : 1;
            int row = i < 4 ? i : i - 4;
            float x = 6 + col * 108;
            float yy = 28 + row * 17;
            boolean locked = CommsSection.locked(m.view.lockMask(), sections[i]);
            c.rect(x, yy, 104, 15, PAN);
            outline(c, x, yy, 104, 15, DIM);
            text(c, sections[i].label().toUpperCase(Locale.ROOT), x + 4, yy + 4.6F, 0.7F, TX);
            button(c, ui, (locked ? "unlock:" : "lock:") + i, x + 66, yy + 2, 36, 11, locked ? "LOCKED" : "OPEN", 0.65F,
                    locked ? BAD : GOOD, locked ? 0xFF101010 : GOOD, locked ? BAD : 0, true, null);
        }
        button(c, ui, "liftall", 114, 79, 104, 15, "LIFT ALL", 0.8F, LINE, TX, 0, m.view.lockMask() != 0, null);
    }

    public static List<String> wrap(Canvas c, String text, float scale, float width) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String trial = line.isEmpty() ? word : line + " " + word;
            if (c.textWidth(trial, scale) > width && !line.isEmpty()) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(trial);
            }
        }
        if (!line.isEmpty()) out.add(line.toString());
        return out;
    }

    private static void list(Canvas c, CommsUi ui, Model m) {
        frame(c, m, "  /  MESSAGES");
        button(c, ui, "back", W - 36, 16, 30, 9, "BACK", 0.65F, LINE, TX, 0, true, null);
        button(c, ui, "up", W - 84, 16, 20, 9, "UP", 0.65F, LINE, TX, 0, true, null);
        button(c, ui, "down", W - 62, 16, 20, 9, "DOWN", 0.55F, LINE, TX, 0, true, null);
        c.rect(6, 28, W - 12, H - 34, FBG);
        outline(c, 6, 28, W - 12, H - 34, DIM);
        List<String[]> lines = new ArrayList<>();
        List<CommsView.Entry> all = m.view.transcript();
        for (int i = all.size() - 1; i >= 0; i--) {
            CommsView.Entry e = all.get(i);
            lines.add(new String[]{e.stamp() + "  " + e.label(), "h"});
            for (String l : wrap(c, e.text().toUpperCase(Locale.ROOT), 0.6F, W - 24)) lines.add(new String[]{l, "t"});
        }
        int rows = 8;
        m.listLines = lines.size();
        m.scroll = Math.max(0, Math.min(m.scroll, Math.max(0, lines.size() - rows)));
        if (lines.isEmpty()) text(c, "NO MESSAGES", 12, 33, 0.7F, DIM2);
        for (int r = 0; r < rows && m.scroll + r < lines.size(); r++) {
            String[] l = lines.get(m.scroll + r);
            text(c, l[0], 11, 31 + r * 8.6F, l[1].equals("h") ? 0.6F : 0.6F, l[1].equals("h") ? LINE : TX);
        }
        if (lines.size() > rows) {
            float track = H - 40;
            float h = Math.max(6, track * rows / lines.size());
            float yy = 31 + (track - h) * m.scroll / Math.max(1, lines.size() - rows);
            c.rect(W - 11, yy, 3, h, DIM2);
        }
    }

    private static void modal(Canvas c, CommsUi ui, Model m) {
        c.rect(0, 12, W, H - 12, 0xB0000000);
        if (m.modal == Modal.CONFIRM) {
            float w = 150;
            float h = 36;
            float x = (W - w) / 2;
            float yy = 30;
            c.rect(x, yy, w, h, PAN);
            outline(c, x, yy, w, h, LINE);
            centred(c, "CONFIRM CHANGE TO " + m.confirm.word(), W / 2F, yy + 6, 0.8F, TX);
            button(c, ui, "confirm", x + 10, yy + 20, 62, 12, "CONFIRM", 0.75F, GOOD, GOOD, 0, true, null);
            button(c, ui, "cancel", x + w - 72, yy + 20, 62, 12, "CANCEL", 0.75F, LINE, TX, 0, true, null);
            return;
        }
        boolean announce = m.modal == Modal.ANNOUNCE;
        boolean evac = m.modal == Modal.EVAC;
        float x = 12;
        float yy = 16;
        float w = W - 24;
        float h = 82;
        c.rect(x, yy, w, h, PAN);
        outline(c, x, yy, w, h, LINE);
        text(c, evac ? "CALL EVACUATION  -  STATE THE REASON" : announce ? "PRIORITY ANNOUNCEMENT" : "MESSAGE CENTCOM", x + 6, yy + 5, 0.85F, evac ? BAD : LINE);
        float bx = x + 6;
        float by = yy + 16;
        float bw = w - 12;
        float bh = 46;
        c.rect(bx, by, bw, bh, FBG);
        outline(c, bx, by, bw, bh, DIM);
        List<String> lines = wrapChars(c, m.text.toUpperCase(Locale.ROOT), 0.7F, bw - 8);
        int rows = 5;
        int first = Math.max(0, lines.size() - rows);
        for (int i = first; i < lines.size(); i++) text(c, lines.get(i), bx + 4, by + 3 + (i - first) * 8.6F, 0.7F, TX);
        if ((System.currentTimeMillis() / 400) % 2 == 0) {
            String last = lines.get(lines.size() - 1);
            c.rect(bx + 4 + c.textWidth(last, 0.7F) + 1, by + 3 + (lines.size() - 1 - first) * 8.6F, 3, 6, LINE);
        }
        String count = m.text.length() + "/" + BannerTiming.ANNOUNCEMENT_LIMIT;
        c.text(count, x + w - 6 - c.textWidth(count, 0.6F), yy + 66, 0.6F, DIM2);
        boolean ready = m.text.strip().length() >= BannerTiming.MIN_MESSAGE;
        text(c, ready ? (evac ? "ENTER  CALL EVACUATION" : "ENTER  SEND") : "TOO SHORT", x + 6, yy + 66, 0.65F, ready ? GOOD : DIM2);
        text(c, "ESC  CANCEL", x + 6, yy + 74, 0.65F, DIM2);
    }

    public static List<String> wrapChars(Canvas c, String text, float scale, float width) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (line.length() > 0 && c.textWidth(line.toString() + ch, scale) > width) {
                int sp = line.lastIndexOf(" ");
                if (sp > 0 && ch != ' ') {
                    out.add(line.substring(0, sp));
                    line = new StringBuilder(line.substring(sp + 1));
                } else {
                    out.add(line.toString());
                    line = new StringBuilder();
                }
            }
            line.append(ch);
        }
        out.add(line.toString());
        return out;
    }

    public static void bootLines(Canvas c, Model m, List<String> lines, int shown, boolean cursor, String last, int lastColour) {
        c.rect(0, 0, W, H, BG);
        float y0 = 8;
        for (int i = 0; i < Math.min(shown, lines.size()); i++) text(c, lines.get(i), 8, y0 + i * 12, 1.0F, LINE);
        if (last != null) text(c, last, 8, y0 + Math.min(shown, lines.size()) * 12, 1.0F, lastColour);
        if (cursor) {
            float y = y0 + (last != null ? lines.size() + 1 : Math.min(shown, lines.size())) * 12;
            c.rect(8, y, 6, 8, LINE);
        }
    }

    public static List<String> bootText(Model m) {
        List<String> lines = new ArrayList<>();
        lines.add(m.kind.title() + " CONSOLE");
        lines.add("READING CARD");
        lines.add("CARD: " + (m.holder + ", " + m.job).toUpperCase(Locale.ROOT));
        lines.add("DATUM LINK: ONLINE");
        return lines;
    }

    public static void booting(Canvas c, Model m, long since, boolean blink) {
        List<String> lines = bootText(m);
        int shown = (int) Math.min(lines.size(), since / CommsScreenState.LINE_TICKS + 1);
        bootLines(c, m, lines, shown, blink && since >= CommsScreenState.LINE_TICKS * lines.size(), null, 0);
    }

    public static void denied(Canvas c, Model m, boolean blink) {
        List<String> lines = bootText(m).subList(0, 3);
        bootLines(c, m, lines, 3, false, "ACCESS DENIED", 0xFF000000 | BAD & 0xFFFFFF);
        if (blink) c.rect(8, 8 + 4 * 12, 6, 8, BAD);
    }

    public static void powerDown(Canvas c, long since) {
        c.rect(0, 0, W, H, BG);
        String[] lines = {"CARD REMOVED", "SESSION CLOSED", "POWERING DOWN"};
        long collapse = 32;
        if (since < collapse) {
            for (int i = 0; i < lines.length; i++) if (since >= i * 9L) text(c, lines[i], 8, 8 + i * 12, 1.0F, LINE);
            return;
        }
        float k = Math.min(1F, (since - collapse) / 10F);
        float h = Math.max(1F, H * (1 - k));
        c.rect(0, 0, W, H, 0xFF000000);
        c.rect(W * (1 - Math.max(0.15F, 1 - k * 0.85F)) / 2, (H - h) / 2, W * Math.max(0.15F, 1 - k * 0.85F), h, since > 44 ? 0xFF3A2C14 : 0xFFA2833F);
    }
}
