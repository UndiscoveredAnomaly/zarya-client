package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.access.Department;
import dev.mirny.zarya.access.IdJob;
import dev.mirny.zarya.access.JobRules;
import dev.mirny.zarya.net.JobListPayload;
import dev.mirny.zarya.net.JobSelectPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class JobSelectorScreen extends Screen {
    record Section(String title, Department department, List<IdJob> jobs) {
    }

    record Rect(int x, int y, int w, int h) {
        boolean has(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private static final List<List<Section>> COLUMNS = List.of(
            List.of(new Section("Command", Department.COMMAND, List.of(IdJob.SITE_DIRECTOR, IdJob.EXECUTIVE_OFFICER, IdJob.RESEARCH_DIRECTOR,
                    IdJob.CHIEF_ENGINEER, IdJob.CHIEF_MEDICAL_OFFICER, IdJob.HEAD_SECURITY, IdJob.HEAD_REACTOR_OPERATIONS, IdJob.REQUISITIONS_LEAD))),
            List.of(new Section("Reactor Operations", Department.REACTOR_OPERATIONS, List.of(IdJob.HEAD_REACTOR_OPERATIONS, IdJob.REACTOR_OPERATOR, IdJob.REACTOR_TECHNICIAN)),
                    new Section("Engineering", Department.ENGINEERING, List.of(IdJob.CHIEF_ENGINEER, IdJob.ENGINEER, IdJob.TECHNICAL_ASSISTANT))),
            List.of(new Section("R&D", Department.RESEARCH, List.of(IdJob.RESEARCH_DIRECTOR, IdJob.SCIENTIST, IdJob.INTERN)),
                    new Section("Residential / Service", Department.SERVICE, List.of(IdJob.FACILITY_TECHNICIAN, IdJob.MESS_TECHNICIAN, IdJob.JANITORIAL))),
            List.of(new Section("Security", Department.SECURITY, List.of(IdJob.HEAD_SECURITY, IdJob.SECURITY_OFFICER, IdJob.SECURITY_CADET)),
                    new Section("Medical", Department.MEDICAL, List.of(IdJob.CHIEF_MEDICAL_OFFICER, IdJob.MEDICAL_DOCTOR, IdJob.MEDICAL_RESIDENT)),
                    new Section("Logistics", Department.REQUISITIONS, List.of(IdJob.REQUISITIONS_LEAD, IdJob.REQUISITIONS_TECHNICIAN))));

    private static final int WHITE = 0xFFF1EDE6;
    private static final int GREY = 0xFF8F8A80;
    private static final int AMBER = 0xFFFFB347;

    private JobListPayload data;
    private IdJob selected;
    private final List<IdJob> order = new ArrayList<>();
    private final List<Object[]> rows = new ArrayList<>();
    private final List<Object[]> headers = new ArrayList<>();
    private Rect button = new Rect(0, 0, 0, 0);

    public JobSelectorScreen(JobListPayload data) {
        super(Component.literal("Select role"));
        this.data = data;
        this.selected = IdJob.byKey(data.current()).orElse(null);
    }

    public void update(JobListPayload fresh) {
        this.data = fresh;
        layout();
    }

    private JobListPayload.Entry entry(IdJob job) {
        for (JobListPayload.Entry e : data.entries()) if (e.key().equals(job.key())) return e;
        return new JobListPayload.Entry(job.key(), 0, JobRules.defaultSlots(job), JobListPayload.LOCKED, "");
    }

    private boolean hasRole() {
        return !data.current().isEmpty();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        net.minecraft.client.Minecraft.getInstance().setScreen(hasRole() ? null : new IntermissionScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        layout();
    }

    private float s() {
        return Theme.scale(height);
    }

    private void layout() {
        rows.clear();
        headers.clear();
        order.clear();
        float s = s();
        int margin = Math.round(32 * s);
        int gap = Math.round(56 * s);
        int colW = (width - 2 * margin - 3 * gap) / 4;
        int rowH = Math.round(42 * s);
        int headH = Math.round(46 * s);
        int top = Math.round(222 * s);
        for (int c = 0; c < COLUMNS.size(); c++) {
            int x = margin + c * (colW + gap);
            int y = top;
            for (Section section : COLUMNS.get(c)) {
                headers.add(new Object[] {section, new Rect(x, y, colW, headH)});
                y += headH;
                for (IdJob job : section.jobs()) {
                    rows.add(new Object[] {job, new Rect(x, y, colW, rowH)});
                    if (!order.contains(job)) order.add(job);
                    y += rowH;
                }
                y += Math.round(40 * s);
            }
        }
        int bw = Math.round(400 * s);
        int bh = Math.round(96 * s);
        button = new Rect(width - margin - bw, Math.round(832 * s), bw, bh);
        if (selected == null && !order.isEmpty()) selected = order.get(0);
    }

    private boolean takeable(IdJob job) {
        return entry(job).state() == JobListPayload.OPEN;
    }

    private void confirm() {
        if (selected == null) return;
        if (selected.key().equals(data.current())) {
            PacketDistributor.sendToServer(new JobSelectPayload(""));
        } else if (takeable(selected)) {
            PacketDistributor.sendToServer(new JobSelectPayload(selected.key()));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0) {
            if (button.has(mx, my)) {
                confirm();
                return true;
            }
            for (Object[] row : rows) {
                if (((Rect) row[1]).has(mx, my)) {
                    selected = (IdJob) row[0];
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            confirm();
            return true;
        }
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_UP) {
            int i = Math.max(0, order.indexOf(selected));
            i = Math.floorMod(i + (key == GLFW.GLFW_KEY_DOWN ? 1 : -1), order.size());
            selected = order.get(i);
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
        float s = s();
        MenuText.draw(g, "SELECT ROLE", 32 * s, 130 * s, Theme.HEADING_EM * s, Theme.HEADING_SPACING, WHITE);
        drawStatus(g, s);
        String hours = String.format(Locale.ROOT, "%.1f H", data.total() / JobRules.HOUR);
        float right = width - 32 * s;
        float labelEm = 16 * s;
        float valueEm = 46 * s;
        MenuText.draw(g, "TOTAL PLAYTIME", right - MenuText.width("TOTAL PLAYTIME", labelEm, 0.22f), 72 * s, labelEm, 0.22f, GREY);
        MenuText.draw(g, hours, right - MenuText.width(hours, valueEm, 0.2f), 126 * s, valueEm, 0.2f, WHITE);
        for (Object[] h : headers) drawHeader(g, s, (Section) h[0], (Rect) h[1]);
        for (Object[] r : rows) drawRow(g, s, (IdJob) r[0], (Rect) r[1], mx, my);
        drawBar(g, s);
    }

    private void drawStatus(GuiGraphics g, float s) {
        float em = 22 * s;
        float x = 36 * s;
        float y = 178 * s;
        String time = clock(data.elapsed());
        String[][] parts = {{"SHIFT ", "g"}, {time, "w"}, {"    ", "g"}, {"ALERT ", "g"}, {data.alert().toUpperCase(Locale.ROOT), "w"},
                {"    ", "g"}, {String.valueOf(data.crew()), "w"}, {" CREW ON SITE", "g"}};
        for (String[] p : parts) {
            MenuText.draw(g, p[0], x, y, em, 0.22f, p[1].equals("w") ? WHITE : GREY);
            x += MenuText.width(p[0], em, 0.22f);
        }
    }

    static String clock(int seconds) {
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    private void drawHeader(GuiGraphics g, float s, Section section, Rect r) {
        int open = 0;
        for (IdJob job : section.jobs()) if (takeable(job)) open++;
        float em = 21 * s;
        float base = r.y() + r.h() * 0.66f;
        MenuText.draw(g, section.title().toUpperCase(Locale.ROOT), r.x() + 24 * s, base, em, 0.18f, WHITE);
        double h = section.department().ordinal() < data.departments().length ? data.departments()[section.department().ordinal()] : 0;
        String info = String.format(Locale.ROOT, "%.1f H    %d OPEN", h / JobRules.HOUR, open);
        float ie = 12 * s;
        MenuText.draw(g, info, r.x() + r.w() - 2 * s - MenuText.width(info, ie, 0.14f), base, ie, 0.14f, 0xFFD9D4CB);
        g.fill(r.x(), r.y() + r.h() - 1, r.x() + r.w(), r.y() + r.h(), 0x88FFFFFF);
    }

    private void drawRow(GuiGraphics g, float s, IdJob job, Rect r, int mx, int my) {
        JobListPayload.Entry e = entry(job);
        boolean sel = job == selected;
        boolean mine = job.key().equals(data.current());
        boolean ok = e.state() == JobListPayload.OPEN;
        int colour = ok || mine ? WHITE : e.state() == JobListPayload.FULL ? 0xFFA09B91 : GREY;
        if (sel) {
            g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), 0x22FFFFFF);
            g.fill(r.x(), r.y(), r.x() + Math.max(2, Math.round(3 * s)), r.y() + r.h(), 0xFFFFFFFF);
            g.fill(r.x(), r.y() + r.h() - 2, r.x() + r.w(), r.y() + r.h(), 0xFFFFFFFF);
        } else {
            if (r.has(mx, my)) g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), 0x10FFFFFF);
            g.fill(r.x(), r.y() + r.h() - 1, r.x() + r.w(), r.y() + r.h(), 0x22FFFFFF);
        }
        float em = 16 * s;
        float base = r.y() + r.h() / 2f + MenuText.CAP_HEIGHT * em / 2f;
        String name = job.displayName().toUpperCase(Locale.ROOT);
        MenuText.draw(g, name, r.x() + 24 * s, base, em, 0.16f, colour);
        String right = mine ? "YOURS" : e.state() == JobListPayload.FULL ? "FULL" : e.state() == JobListPayload.LOCKED ? needs(e.note())
                : e.slots() >= JobRules.UNLIMITED ? "OPEN" : (e.slots() - e.free()) + " / " + e.slots();
        float re = 12 * s;
        MenuText.draw(g, right, r.x() + r.w() - 2 * s - MenuText.width(right, re, 0.14f), base, re, 0.14f, colour);
    }

    static String needs(String note) {
        String t = note.toLowerCase(Locale.ROOT);
        int h = t.indexOf(" h");
        if (h > 0) return t.substring(0, h).toUpperCase(Locale.ROOT) + " H";
        int m = t.indexOf(" min");
        if (m > 0) return t.substring(0, m).toUpperCase(Locale.ROOT) + " MIN";
        return "LOCKED";
    }

    private void drawBar(GuiGraphics g, float s) {
        int margin = Math.round(32 * s);
        g.fill(margin, Math.round(812 * s), width - margin, Math.round(812 * s) + 1, 0x55FFFFFF);
        if (selected == null) return;
        JobListPayload.Entry e = entry(selected);
        MenuText.draw(g, selected.displayName().toUpperCase(Locale.ROOT), margin, 880 * s, 46 * s, 0.22f, WHITE);
        int slots = e.slots();
        String sub = selected.department().displayName().toUpperCase(Locale.ROOT) + "    " + (slots >= JobRules.UNLIMITED ? "UNLIMITED SLOTS" : e.free() + " OF " + slots + " SLOTS FREE");
        MenuText.draw(g, sub, margin, 906 * s, 14 * s, 0.2f, GREY);
        float scale = Math.max(0.6f, 15 * s / 9f);
        int descX = Math.round(width * 0.38f);
        int descW = Math.round(width * 0.34f);
        g.pose().pushPose();
        g.pose().translate(descX, 842 * s, 0);
        g.pose().scale(scale, scale, 1f);
        int y = 0;
        for (var line : font.split(Component.literal(JobText.describe(selected)), Math.round(descW / scale))) {
            g.drawString(font, line, 0, y, 0xFFD9D4CB, false);
            y += 13;
        }
        g.pose().popPose();
        if (!data.message().isEmpty()) {
            MenuText.draw(g, data.message().toUpperCase(Locale.ROOT), margin, 800 * s, 14 * s, 0.18f, AMBER);
        }
        boolean mine = selected.key().equals(data.current());
        boolean can = mine || e.state() == JobListPayload.OPEN;
        String label = mine ? "LEAVE ROLE" : e.state() == JobListPayload.FULL ? "FULL" : e.state() == JobListPayload.LOCKED ? needs(e.note()) : "TAKE ROLE";
        int dim = can ? 0xFF : 0x66;
        int bar = Math.max(2, Math.round(4 * s));
        g.fill(button.x(), button.y(), button.x() + bar, button.y() + button.h(), dim << 24 | 0xFFFFFF);
        g.fill(button.x(), button.y() + button.h() - 2, button.x() + button.w(), button.y() + button.h(), dim << 24 | 0xFFFFFF);
        MenuText.draw(g, label, button.x() + 30 * s, button.y() + 52 * s, 40 * s, 0.22f, dim << 24 | 0xF1EDE6);
        if (can) MenuText.draw(g, "PRESS ENTER", button.x() + 30 * s, button.y() + 78 * s, 13 * s, 0.22f, GREY);
    }
}
