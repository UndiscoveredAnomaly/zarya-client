package dev.mirny.zarya.client.comms;

import static dev.mirny.zarya.client.comms.CommsPages.BAD;
import static dev.mirny.zarya.client.comms.CommsPages.BG;
import static dev.mirny.zarya.client.comms.CommsPages.DIM;
import static dev.mirny.zarya.client.comms.CommsPages.DIM2;
import static dev.mirny.zarya.client.comms.CommsPages.FBG;
import static dev.mirny.zarya.client.comms.CommsPages.GOOD;
import static dev.mirny.zarya.client.comms.CommsPages.HDR;
import static dev.mirny.zarya.client.comms.CommsPages.HOVER;
import static dev.mirny.zarya.client.comms.CommsPages.LINE;
import static dev.mirny.zarya.client.comms.CommsPages.PAN;
import static dev.mirny.zarya.client.comms.CommsPages.TX;
import static dev.mirny.zarya.client.comms.CommsPages.W;

import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.AccessRegion;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.access.IdCardRules;
import dev.mirny.zarya.access.IdJob;
import dev.mirny.zarya.access.IdTier;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.comms.CommsConsoleKind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class IdPages {
    private static final List<IdJob> TRIM_ORDER = new ArrayList<>(Arrays.asList(IdJob.values()));

    static {
        TRIM_ORDER.sort(Comparator.comparingInt((IdJob j) -> j.department().ordinal()).thenComparingInt(Enum::ordinal));
    }

    private IdPages() {
    }

    static List<IdJob> trimOrder() {
        return TRIM_ORDER;
    }

    static void online(Canvas c, CommsUi ui, CommsPages.Model m) {
        if (m.kind == CommsConsoleKind.TRIM) trim(c, ui, m);
        else identification(c, ui, m);
    }

    private static float fit(Canvas c, String s, float scale, float w) {
        while (c.textWidth(s, scale) > w && scale > 0.3F) scale -= 0.05F;
        return scale;
    }

    private static void label(Canvas c, String s, float x, float y) {
        CommsPages.text(c, s, x, y, 0.5F, DIM2);
    }

    private static String describe(IdCardData d, String none) {
        return d == null ? none : d.name() + " (" + d.jobTitle() + ")";
    }

    private static void row(Canvas c, float x, float y, float w, float h, String s, boolean empty) {
        c.rect(x, y, w, h, HDR);
        CommsPages.outline(c, x, y, w, h, empty ? DIM : LINE);
        float k = fit(c, s, 0.6F, w - 6);
        CommsPages.text(c, s, x + 3, y + (h - 8 * k) / 2 + 0.5F, k, empty ? DIM2 : TX);
    }

    private static void field(Canvas c, CommsUi ui, String id, float x, float y, float w, float h, String value, boolean editing,
                              boolean enabled, String typed) {
        c.rect(x, y, w, h, FBG);
        CommsPages.outline(c, x, y, w, h, editing ? GOOD : enabled ? LINE : DIM);
        String shown = editing ? typed : value;
        float k = fit(c, shown, 0.6F, w - 8);
        float ty = y + (h - 8 * k) / 2 + 0.5F;
        CommsPages.text(c, shown, x + 3, ty, k, enabled || editing ? TX : DIM2);
        if (editing && (System.currentTimeMillis() / 400) % 2 == 0) c.rect(x + 3 + c.textWidth(shown, k) + 0.5F, ty, 1.5F, 8 * k, LINE);
        if (ui != null && enabled && !editing) ui.add(id, x, y, w, h);
    }

    private static Set<AccessFlag> trimFlags(IdCardData d) {
        if (d == null) return EnumSet.noneOf(AccessFlag.class);
        return d.trimJob().map(IdJob::defaultFlags).orElseGet(() -> EnumSet.noneOf(AccessFlag.class));
    }

    private static void box(Canvas c, float x, float y, boolean on, boolean live) {
        CommsPages.outline(c, x, y, 5, 5, live ? LINE : DIM);
        if (on) c.rect(x + 1, y + 1, 3, 3, live ? GOOD : DIM2);
    }

    private static void identification(Canvas c, CommsUi ui, CommsPages.Model m) {
        boolean editing = m.modal == CommsPages.Modal.NAME || m.modal == CommsPages.Modal.TITLE || m.modal == CommsPages.Modal.AGE;
        if (m.dropdown) {
            templates(c, ui, m);
            return;
        }
        CommsPages.frame(c, m, "");
        if (editing) {
            c.rect(W - 128, 1, 127, 10, HDR);
            String hint = "ENTER SAVE   ESC CANCEL";
            CommsPages.text(c, hint, W - 5 - c.textWidth(hint, 0.6F), 3.2F, 0.6F, DIM2);
        }
        IdCardData t = m.target;
        boolean has = t != null;
        label(c, "AUTHORIZER", 5, 13.5F);
        row(c, 5, 19, 90, 9, describe(m.auth, "NO CARD"), m.auth == null);
        label(c, "ID CARD", 5, 30);
        row(c, 5, 35, 90, 9, describe(t, "NO CARD"), !has);
        label(c, "NAME", 5, 48.5F);
        field(c, ui, "name", 28, 46, 44, 9, has ? t.name() : "", m.modal == CommsPages.Modal.NAME, has, m.text);
        field(c, ui, "age", 74, 46, 21, 9, has ? t.age() + " YRS" : "", m.modal == CommsPages.Modal.AGE, has, m.text);
        label(c, "JOB TITLE", 5, 59.5F);
        field(c, ui, "title", 28, 57, 67, 9, has ? t.jobTitle() : "", m.modal == CommsPages.Modal.TITLE, has, m.text);
        label(c, "TEMPLATES", 5, 70);
        boolean over = has && ui != null && ui.hover(5, 75, 90, 9);
        c.rect(5, 75, 90, 9, over ? HOVER : FBG);
        CommsPages.outline(c, 5, 75, 90, 9, has ? LINE : DIM);
        CommsPages.text(c, "Select a template...", 8, 77.5F, 0.6F, DIM2);
        c.tri(86, 78, 92, 78, 89, 81.5F, has ? LINE : DIM);
        if (ui != null && has) ui.add("tpl", 5, 75, 90, 9);
        access(c, ui, m);
    }

    private static void access(Canvas c, CommsUi ui, CommsPages.Model m) {
        IdCardData t = m.target;
        boolean has = t != null;
        IdTier tier = m.targetTier;
        Set<AccessFlag> card = has ? t.accessFlags() : EnumSet.noneOf(AccessFlag.class);
        Set<AccessFlag> trim = trimFlags(t);
        int inTrim = 0;
        for (AccessFlag f : trim) if (card.contains(f)) inTrim++;
        String[] tabs = {"TRIM " + inTrim + "/" + trim.size(),
                "EXTRAS " + IdCardRules.extras(card, trim).size() + (tier.unlimited() ? "" : "/" + tier.extrasCap())};
        float tx = 99;
        for (int i = 0; i < 2; i++) {
            float w = c.textWidth(tabs[i], 0.65F) + 12;
            boolean sel = m.tab == i;
            c.rect(tx, 14, w, 10, sel ? HOVER : PAN);
            c.rect(tx, 23, w, 1, sel ? LINE : DIM);
            CommsPages.text(c, tabs[i], tx + 6, 16.2F, 0.65F, sel ? TX : DIM2);
            if (ui != null) ui.add("tab:" + i, tx, 14, w, 10);
            tx += w + 2;
        }
        c.rect(99, 25, 121, 1, DIM);
        if (!has) return;
        List<AccessRegion> regions = new ArrayList<>();
        for (AccessRegion r : AccessRegion.values()) if (!flagsOf(r, m.tab, trim).isEmpty()) regions.add(r);
        if (regions.isEmpty()) return;
        AccessRegion selected = regions.get(0);
        for (AccessRegion r : regions) if (r.ordinal() == m.region) selected = r;
        for (int i = 0; i < regions.size(); i++) {
            AccessRegion r = regions.get(i);
            float y = 27 + i * 8.6F;
            boolean sel = r == selected;
            c.rect(99, y, 44, 8, sel ? HOVER : BG);
            if (sel) c.rect(99, y, 1, 8, LINE);
            List<AccessFlag> fl = flagsOf(r, m.tab, trim);
            int on = 0;
            for (AccessFlag f : fl) if (card.contains(f)) on++;
            if (on == fl.size()) c.rect(102, y + 2, 4, 4, GOOD);
            else if (on > 0) c.rect(102, y + 3, 4, 2, 0xFFE0B040);
            else CommsPages.outline(c, 102, y + 2, 4, 4, DIM);
            float k = fit(c, r.label().toUpperCase(Locale.ROOT), 0.55F, 35);
            CommsPages.text(c, r.label().toUpperCase(Locale.ROOT), 108, y + (8 - 8 * k) / 2 + 0.5F, k, sel ? TX : DIM2);
            if (ui != null) ui.add("reg:" + r.ordinal(), 99, y, 44, 8);
        }
        c.rect(144, 27, 1, 72, DIM);
        List<AccessFlag> list = flagsOf(selected, m.tab, trim);
        for (int i = 0; i < list.size(); i++) {
            AccessFlag f = list.get(i);
            float y = 27 + i * 9.4F;
            boolean on = card.contains(f);
            boolean live = m.tab == 1 && (on || IdCardRules.canAdd(tier, card, trim, f));
            boolean hot = live && ui != null && ui.hover(147, y, 72, 8.6F);
            c.rect(147, y, 72, 8.6F, hot ? HOVER : HDR);
            CommsPages.outline(c, 147, y, 72, 8.6F, on && m.tab == 1 ? GOOD : DIM);
            box(c, 150, y + 1.8F, on, live || m.tab == 0);
            float k = fit(c, f.displayName(), 0.55F, 60);
            CommsPages.text(c, f.displayName(), 158, y + (8.6F - 8 * k) / 2 + 0.5F, k, live || m.tab == 0 ? TX : DIM2);
            if (ui != null && live) ui.add("flag:" + f.ordinal(), 147, y, 72, 8.6F);
        }
    }

    private static List<AccessFlag> flagsOf(AccessRegion r, int tab, Set<AccessFlag> trim) {
        List<AccessFlag> out = new ArrayList<>();
        for (AccessFlag f : r.flags()) if (tab == 0 == trim.contains(f)) out.add(f);
        return out;
    }

    private static void templates(Canvas c, CommsUi ui, CommsPages.Model m) {
        CommsPages.frame(c, m, "  /  TEMPLATES");
        CommsPages.button(c, ui, "tplclose", W - 36, 16, 30, 9, "CLOSE", 0.65F, LINE, TX, 0, true, null);
        IdJob[] jobs = IdJob.values();
        for (int i = 0; i < jobs.length; i++) {
            float x = 5 + (i / 8) * 72;
            float y = 28 + (i % 8) * 9;
            CommsPages.button(c, ui, "tpl:" + i, x, y, 70, 8, jobs[i].displayName(), 0.5F, DIM, TX, 0, true, null);
        }
    }

    private static void trim(Canvas c, CommsUi ui, CommsPages.Model m) {
        CommsPages.frame(c, m, "");
        IdCardData card = m.target;
        IdTier tier = m.targetTier;
        IdJob current = card == null ? null : card.trimJob().orElse(null);
        IdJob selected = m.selTrim >= 0 && m.selTrim < IdJob.values().length ? IdJob.values()[m.selTrim] : current != null ? current : TRIM_ORDER.get(0);
        for (int i = 0; i < TRIM_ORDER.size(); i++) {
            IdJob j = TRIM_ORDER.get(i);
            float x = 5 + (i / 11) * 66;
            float y = 14 + (i % 11) * 7.7F;
            boolean ok = IdCardRules.canTrim(tier, j.tier());
            boolean sel = j == selected;
            boolean hot = ok && ui != null && ui.hover(x, y, 64, 7.1F);
            c.rect(x, y, 64, 7.1F, sel ? HOVER : hot ? HOVER : PAN);
            CommsPages.outline(c, x, y, 64, 7.1F, sel ? LINE : DIM);
            c.rect(x + 2, y + 1.7F, 4, 4, 0xFF000000 | j.department().rgb());
            float k = fit(c, j.displayName(), 0.5F, 54);
            CommsPages.text(c, j.displayName(), x + 9, y + (7.1F - 8 * k) / 2 + 0.5F, k, ok ? TX : DIM2);
            if (ui != null && ok) ui.add("trim:" + j.ordinal(), x, y, 64, 7.1F);
        }
        label(c, "ID CARD", 141, 13.5F);
        row(c, 141, 19, 78, 9, describe(card, "NO CARD"), card == null);
        String name = selected.displayName();
        float nk = fit(c, name, 0.8F, 76);
        CommsPages.text(c, name, 141, 32, nk, TX);
        List<AccessFlag> flags = new ArrayList<>(selected.defaultFlags());
        int rows = 6;
        m.scroll = Math.max(0, Math.min(m.scroll, Math.max(0, flags.size() - rows)));
        for (int i = 0; i < rows && m.scroll + i < flags.size(); i++) {
            AccessFlag f = flags.get(m.scroll + i);
            float y = 41 + i * 6.6F;
            box(c, 141, y, true, true);
            float k = fit(c, f.displayName(), 0.55F, 66);
            CommsPages.text(c, f.displayName(), 149, y + 0.2F, k, TX);
        }
        if (flags.size() > rows) {
            CommsPages.button(c, ui, "up", 141, 82, 37, 8, "UP", 0.55F, LINE, TX, 0, m.scroll > 0, null);
            CommsPages.button(c, ui, "down", 182, 82, 37, 8, "DOWN", 0.55F, LINE, TX, 0, m.scroll < flags.size() - rows, null);
        }
        boolean can = card != null && selected != current && IdCardRules.canTrim(tier, selected.tier());
        CommsPages.button(c, ui, "apply", 141, 91, 78, 9, "APPLY TRIM", 0.7F, GOOD, GOOD, 0, can, null);
    }
}
