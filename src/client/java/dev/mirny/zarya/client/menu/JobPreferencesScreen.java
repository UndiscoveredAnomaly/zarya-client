package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.access.Department;
import dev.mirny.zarya.access.IdJob;
import dev.mirny.zarya.net.IntermissionActionPayload;
import dev.mirny.zarya.net.IntermissionPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class JobPreferencesScreen extends Screen {
    private static final int WHITE = 0xFFF1EDE6;
    private static final int GREY = 0xFF8F8A80;
    private static final int GOLD = 0xFFF0C94E;
    private static final String[] PIPS = {"H", "M", "L", "N"};
    private static final int[] PIP_LEVEL = {3, 2, 1, 0};

    private static final List<List<JobSelectorScreen.Section>> COLUMNS = List.of(
            List.of(new JobSelectorScreen.Section("Command", Department.COMMAND, List.of(IdJob.SITE_DIRECTOR, IdJob.EXECUTIVE_OFFICER)),
                    new JobSelectorScreen.Section("Reactor Operations", Department.REACTOR_OPERATIONS, List.of(IdJob.HEAD_REACTOR_OPERATIONS, IdJob.REACTOR_TECHNICIAN, IdJob.REACTOR_OPERATOR)),
                    new JobSelectorScreen.Section("Logistics", Department.REQUISITIONS, List.of(IdJob.REQUISITIONS_LEAD, IdJob.REQUISITIONS_TECHNICIAN))),
            List.of(new JobSelectorScreen.Section("Engineering", Department.ENGINEERING, List.of(IdJob.CHIEF_ENGINEER, IdJob.ENGINEER, IdJob.TECHNICAL_ASSISTANT)),
                    new JobSelectorScreen.Section("R&D", Department.RESEARCH, List.of(IdJob.RESEARCH_DIRECTOR, IdJob.SCIENTIST, IdJob.INTERN))),
            List.of(new JobSelectorScreen.Section("Security", Department.SECURITY, List.of(IdJob.HEAD_SECURITY, IdJob.SECURITY_OFFICER, IdJob.SECURITY_CADET)),
                    new JobSelectorScreen.Section("Medical", Department.MEDICAL, List.of(IdJob.CHIEF_MEDICAL_OFFICER, IdJob.MEDICAL_DOCTOR, IdJob.MEDICAL_RESIDENT))),
            List.of(new JobSelectorScreen.Section("Residential / Service", Department.SERVICE, List.of(IdJob.FACILITY_TECHNICIAN, IdJob.MESS_TECHNICIAN, IdJob.JANITORIAL))));

    private static final List<IdJob> FALLBACKS = List.of(IdJob.FACILITY_TECHNICIAN, IdJob.MESS_TECHNICIAN, IdJob.JANITORIAL,
            IdJob.TECHNICAL_ASSISTANT, IdJob.INTERN, IdJob.MEDICAL_RESIDENT, IdJob.REQUISITIONS_TECHNICIAN);

    private final Screen parent;
    private final List<Object[]> pips = new ArrayList<>();
    private JobSelectorScreen.Rect back = new JobSelectorScreen.Rect(0, 0, 0, 0);
    private JobSelectorScreen.Rect reset = new JobSelectorScreen.Rect(0, 0, 0, 0);
    private JobSelectorScreen.Rect fallbackRow = new JobSelectorScreen.Rect(0, 0, 0, 0);

    public JobPreferencesScreen(Screen parent) {
        super(Component.literal("Job preferences"));
        this.parent = parent;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float s() {
        return Theme.scale(height);
    }

    private IntermissionPayload.Pref pref(IdJob job) {
        IntermissionPayload d = IntermissionState.get();
        if (d != null) for (IntermissionPayload.Pref p : d.prefs()) if (p.key().equals(job.key())) return p;
        return new IntermissionPayload.Pref(job.key(), IntermissionPayload.LOCKED, "", 0);
    }

    private void act(IntermissionActionPayload.Action action, String key, int value) {
        PacketDistributor.sendToServer(new IntermissionActionPayload(action, key, value));
    }

    private void cycleFallback() {
        IntermissionPayload d = IntermissionState.get();
        if (d == null) return;
        int i = 0;
        for (int k = 0; k < FALLBACKS.size(); k++) if (FALLBACKS.get(k).key().equals(d.fallback())) i = k;
        for (int step = 1; step <= FALLBACKS.size(); step++) {
            IdJob next = FALLBACKS.get((i + step) % FALLBACKS.size());
            if (pref(next).state() == IntermissionPayload.OPEN) {
                act(IntermissionActionPayload.Action.FALLBACK, next.key(), 0);
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0) {
            if (back.has(mx, my)) {
                onClose();
                return true;
            }
            if (reset.has(mx, my)) {
                act(IntermissionActionPayload.Action.CLEAR_PREFS, "", 0);
                return true;
            }
            if (fallbackRow.has(mx, my)) {
                cycleFallback();
                return true;
            }
            for (Object[] p : pips) {
                if (((JobSelectorScreen.Rect) p[2]).has(mx, my)) {
                    act(IntermissionActionPayload.Action.PREF, ((IdJob) p[0]).key(), (Integer) p[1]);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        Theme.drawBackground(g, width, height, 1f);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        pips.clear();
        float s = s();
        MenuText.draw(g, "JOB PREFERENCES", 32 * s, 130 * s, Theme.HEADING_EM * s, Theme.HEADING_SPACING, WHITE);
        drawSub(g, s);
        int left = IntermissionState.secondsLeft();
        String time = String.format(Locale.ROOT, "%02d:%02d", left / 60, left % 60);
        float right = width - 48 * s;
        String label = "NEXT SHIFT BEGINS IN";
        MenuText.draw(g, label, right - MenuText.width(label, 14 * s, 0.24f), 60 * s, 14 * s, 0.24f, GREY);
        MenuText.draw(g, time, right - MenuText.width(time, 92 * s, 0.14f), 140 * s, 92 * s, 0.14f, WHITE);

        int margin = Math.round(32 * s);
        int gap = Math.round(56 * s);
        int colW = (width - 2 * margin - 3 * gap) / 4;
        int rowH = Math.round(42 * s);
        int headH = Math.round(44 * s);
        int bottomY = Math.round(262 * s);
        int lastColY = bottomY;
        for (int c = 0; c < COLUMNS.size(); c++) {
            int x = margin + c * (colW + gap);
            int y = bottomY;
            for (JobSelectorScreen.Section section : COLUMNS.get(c)) {
                MenuText.draw(g, section.title().toUpperCase(Locale.ROOT), x + 4 * s, y + headH * 0.62f, 18 * s, 0.18f, WHITE);
                g.fill(x, y + headH - 2, x + colW, y + headH - 1, 0x80FFFFFF);
                y += headH;
                for (IdJob job : section.jobs()) {
                    drawRow(g, s, job, x, y, colW, rowH, mx, my);
                    y += rowH;
                }
                y += Math.round(34 * s);
            }
            if (c == COLUMNS.size() - 1) lastColY = y;
        }
        int x4 = margin + 3 * (colW + gap);
        MenuText.draw(g, "IF NONE CAN BE FILLED", x4 + 4 * s, lastColY + headH * 0.62f, 18 * s, 0.18f, WHITE);
        g.fill(x4, lastColY + headH - 2, x4 + colW, lastColY + headH - 1, 0x80FFFFFF);
        IntermissionPayload d = IntermissionState.get();
        String fb = d == null ? "" : IdJob.byKey(d.fallback()).map(IdJob::displayName).orElse("").toUpperCase(Locale.ROOT);
        fallbackRow = new JobSelectorScreen.Rect(x4, lastColY + headH, colW, rowH);
        if (fallbackRow.has(mx, my)) g.fill(x4, lastColY + headH, x4 + colW, lastColY + headH + rowH, 0x10FFFFFF);
        float em = 14 * s;
        float base = lastColY + headH + rowH / 2f + MenuText.CAP_HEIGHT * em / 2f;
        MenuText.draw(g, fb, x4 + 4 * s, base, em, 0.15f, WHITE);
        MenuText.draw(g, "CHANGE", x4 + colW - MenuText.width("CHANGE", 11 * s, 0.14f), base, 11 * s, 0.14f, GREY);
        g.fill(x4, lastColY + headH + rowH - 1, x4 + colW, lastColY + headH + rowH, 0x24FFFFFF);
        MenuText.draw(g, "H HIGH   M MEDIUM   L LOW   N NEVER", x4 + 4 * s, lastColY + headH + rowH + 40 * s, 11 * s, 0.14f, GREY);

        back = new JobSelectorScreen.Rect(margin, Math.round(850 * s), Math.round(573 * s), Math.round(90 * s));
        int bar = Math.max(2, Math.round(5 * s));
        if (back.has(mx, my)) g.fill(back.x(), back.y(), back.x() + back.w(), back.y() + back.h(), 0x14FFFFFF);
        g.fill(back.x(), back.y(), back.x() + bar, back.y() + back.h(), 0xFFFFFFFF);
        g.fill(back.x(), back.y() + back.h() - 2, back.x() + back.w(), back.y() + back.h(), 0xFFFFFFFF);
        MenuText.draw(g, "SAVE AND BACK", back.x() + 33 * s, back.y() + back.h() / 2f + MenuText.CAP_HEIGHT * 28 * s / 2f, 28 * s, 0.2f, 0xFFFFFFFF);
        reset = new JobSelectorScreen.Rect(Math.round(640 * s), Math.round(872 * s), Math.round(300 * s), Math.round(56 * s));
        if (reset.has(mx, my)) g.fill(reset.x(), reset.y(), reset.x() + reset.w(), reset.y() + reset.h(), 0x10FFFFFF);
        MenuText.draw(g, "RESET", reset.x() + 28 * s, reset.y() + reset.h() / 2f + MenuText.CAP_HEIGHT * 17 * s / 2f, 17 * s, 0.2f, 0xFFBDB7AC);
        g.fill(reset.x(), reset.y() + reset.h() - 1, reset.x() + reset.w(), reset.y() + reset.h(), 0x38FFFFFF);
    }

    private void drawSub(GuiGraphics g, float s) {
        float em = 22 * s;
        float x = 36 * s;
        String[][] parts = {{"ONE ", "g"}, {"HIGH", "w"}, {"    ANY NUMBER OF MEDIUM AND LOW    UNSET MEANS NEVER", "g"}};
        for (String[] p : parts) {
            MenuText.draw(g, p[0], x, 178 * s, em, 0.22f, p[1].equals("w") ? WHITE : GREY);
            x += MenuText.width(p[0], em, 0.22f);
        }
    }

    private void drawRow(GuiGraphics g, float s, IdJob job, int x, int y, int w, int h, int mx, int my) {
        IntermissionPayload.Pref p = pref(job);
        boolean locked = p.state() == IntermissionPayload.LOCKED;
        float em = 14 * s;
        float base = y + h / 2f + MenuText.CAP_HEIGHT * em / 2f;
        MenuText.draw(g, job.displayName().toUpperCase(Locale.ROOT), x + 4 * s, base, em, 0.15f, locked ? 0xFF6F6B63 : WHITE);
        g.fill(x, y + h - 1, x + w, y + h, 0x24FFFFFF);
        if (locked) {
            String needs = JobSelectorScreen.needs(p.note());
            String t = needs.startsWith("LOCKED") ? needs : "NEEDS " + needs;
            float re = 11 * s;
            MenuText.draw(g, t, x + w - 2 * s - MenuText.width(t, re, 0.14f), base, re, 0.14f, 0xFF6F6B63);
            return;
        }
        int pw = Math.round(27 * s);
        int ph = Math.round(22 * s);
        int space = Math.round(6 * s);
        int px = x + w - 2 - (4 * pw + 3 * space);
        int py = y + (h - ph) / 2;
        for (int i = 0; i < 4; i++) {
            int level = PIP_LEVEL[i];
            int rx = px + i * (pw + space);
            boolean on = p.level() == level && (level != 0 || p.level() == 0);
            boolean selected = level == 0 ? p.level() == 0 : p.level() == level;
            int fill = selected && level == 3 ? GOLD : selected ? 0xFFFFFFFF : 0;
            if (fill != 0) g.fill(rx, py, rx + pw, py + ph, fill);
            int border = selected ? fill : 0x4DFFFFFF;
            g.fill(rx, py, rx + pw, py + 1, border);
            g.fill(rx, py + ph - 1, rx + pw, py + ph, border);
            g.fill(rx, py, rx + 1, py + ph, border);
            g.fill(rx + pw - 1, py, rx + pw, py + ph, border);
            if (!selected && mx >= rx && mx < rx + pw && my >= py && my < py + ph) g.fill(rx, py, rx + pw, py + ph, 0x20FFFFFF);
            float pe = 11 * s;
            MenuText.draw(g, PIPS[i], rx + (pw - MenuText.width(PIPS[i], pe, 0f)) / 2f, py + ph / 2f + MenuText.CAP_HEIGHT * pe / 2f, pe, 0f, selected ? 0xFF000000 : 0xFF9A958B);
            pips.add(new Object[] {job, level, new JobSelectorScreen.Rect(rx, py, pw, ph)});
        }
    }
}
