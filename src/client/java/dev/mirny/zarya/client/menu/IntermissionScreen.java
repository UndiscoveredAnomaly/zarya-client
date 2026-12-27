package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.net.IntermissionActionPayload;
import dev.mirny.zarya.net.IntermissionPayload;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.network.PacketDistributor;

public final class IntermissionScreen extends Screen {
    private static final int WHITE = 0xFFF1EDE6;
    private static final int GREY = 0xFF8F8A80;
    private static final int BUTTON = 0xFFD9D4CB;
    private static final int DIM = 0xFF55524C;

    private static boolean joinRequested;

    public static boolean takeJoinRequest() {
        boolean was = joinRequested;
        joinRequested = false;
        return was;
    }

    private boolean running() {
        IntermissionPayload d = data();
        return d != null && d.running();
    }

    private enum Id { CHARACTER, JOBS, READY, SYNDICATE, OPTIONS, DISCONNECT }

    private final LobbyChatBox chat = new LobbyChatBox();
    private IntermissionScreen.Box chatBox = new Box(0, 0, 0, 0);
    private final java.util.Map<Id, Box> buttons = new java.util.EnumMap<>(Id.class);
    private Box inputBox = new Box(0, 0, 0, 0);

    record Box(int x, int y, int w, int h) {
        boolean has(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    public IntermissionScreen() {
        super(Component.literal("Intermission"));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float s() {
        return Theme.scale(height);
    }

    private IntermissionPayload data() {
        return IntermissionState.get();
    }

    @Override
    protected void init() {
        chat.init(minecraft, font);
        PacketDistributor.sendToServer(new IntermissionActionPayload(IntermissionActionPayload.Action.REFRESH, "", 0));
        PacketDistributor.sendToServer(dev.mirny.zarya.net.CharacterActionPayload.of(dev.mirny.zarya.net.CharacterActionPayload.Action.REFRESH, 0));
    }

    private void layout() {
        float s = s();
        buttons.clear();
        int x = Math.round(32 * s);
        int w = Math.round(573 * s);
        buttons.put(Id.CHARACTER, new Box(x, Math.round(292 * s), w, Math.round(70 * s)));
        buttons.put(Id.JOBS, new Box(x, Math.round(380 * s), w, Math.round(70 * s)));
        buttons.put(Id.READY, new Box(x, Math.round(468 * s), w, Math.round(110 * s)));
        buttons.put(Id.SYNDICATE, new Box(x, Math.round(608 * s), w, Math.round(56 * s)));
        buttons.put(Id.OPTIONS, new Box(x, Math.round(676 * s), w, Math.round(56 * s)));
        buttons.put(Id.DISCONNECT, new Box(x, Math.round(744 * s), w, Math.round(56 * s)));
        int chatW = Math.round(582 * s);
        int chatX = width - Math.round(48 * s) - chatW;
        chatBox = new Box(chatX, Math.round(336 * s), chatW, Math.round(560 * s));
        inputBox = new Box(chatX, Math.round(910 * s), chatW, Math.round(44 * s));
        chat.layout(s, chatBox, inputBox, font);
    }

    private boolean enabled(Id id) {
        if (id == Id.JOBS) return CharacterState.has() && !running();
        if (id == Id.READY) return CharacterState.has();
        return id != Id.SYNDICATE;
    }

    private void press(Id id) {
        Minecraft mc = Minecraft.getInstance();
        IntermissionPayload d = data();
        switch (id) {
            case CHARACTER -> mc.setScreen(new CharacterScreen(this));
            case JOBS -> mc.setScreen(new JobPreferencesScreen(this));
            case READY -> {
                if (running()) {
                    joinRequested = true;
                    PacketDistributor.sendToServer(new IntermissionActionPayload(IntermissionActionPayload.Action.JOIN, "", 0));
                } else {
                    PacketDistributor.sendToServer(new IntermissionActionPayload(IntermissionActionPayload.Action.READY, "", d != null && d.myReady() ? 0 : 1));
                }
            }
            case OPTIONS -> mc.setScreen(new OptionsScreen(this, mc.options));
            case DISCONNECT -> {
                if (mc.level != null) mc.level.disconnect();
                mc.disconnect();
                mc.setScreen(new TitleScreen());
            }
            default -> {
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        layout();
        if (chat.mouseClicked(mx, my, b)) return true;
        if (b == 0) {
            for (var e : buttons.entrySet()) {
                if (e.getValue().has(mx, my) && enabled(e.getKey())) {
                    press(e.getKey());
                    return true;
                }
            }
            Style style = chat.styleAt(font, mx, my);
            if (style != null && style.getClickEvent() != null && handleComponentClicked(style)) return true;
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        return chat.mouseScrolled(mx, my, scrollY) || super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    protected void insertText(String text, boolean overwrite) {
        chat.insert(text, overwrite);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (chat.typing()) return chat.charTyped(c, mods);
        if (c == 't' || c == 'T') {
            chat.startTyping("");
            return true;
        }
        if (c == '/') {
            chat.startTyping("/");
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        return chat.keyPressed(key, scan, mods) || super.keyPressed(key, scan, mods);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        Theme.drawBackground(g, width, height, 1f);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        layout();
        float s = s();
        IntermissionPayload d = data();
        MenuText.draw(g, running() ? "LOBBY" : "INTERMISSION", 32 * s, 130 * s, Theme.HEADING_EM * s, Theme.HEADING_SPACING, WHITE);
        int ready = d == null ? 0 : d.ready().size();
        int crew = d == null ? 0 : d.connected();
        drawSub(g, s, d == null ? 0 : d.shift(), crew, ready);
        drawTimer(g, s);
        for (var e : buttons.entrySet()) drawButton(g, s, e.getKey(), e.getValue(), mx, my, d);
        drawReady(g, s, d);
        drawChat(g, s);
        chat.render(g, font, mx, my, partial);
        Style hover = chat.styleAt(font, mx, my);
        if (hover != null && hover.getHoverEvent() != null) g.renderComponentHoverEffect(font, hover, mx, my);
    }

    private void drawSub(GuiGraphics g, float s, int shift, int crew, int ready) {
        float em = 22 * s;
        float x = 36 * s;
        String[][] parts = {{"SHIFT ", "g"}, {String.format(Locale.ROOT, "%02d", shift), "w"}, {"    ", "g"}, {String.valueOf(crew), "w"},
                {" CREW CONNECTED", "g"}, {"    ", "g"}, {String.valueOf(ready), "w"}, {running() ? " ON DUTY" : " READY", "g"}};
        for (String[] p : parts) {
            MenuText.draw(g, p[0], x, 178 * s, em, 0.22f, p[1].equals("w") ? WHITE : GREY);
            x += MenuText.width(p[0], em, 0.22f);
        }
    }

    private void drawTimer(GuiGraphics g, float s) {
        boolean live = running();
        int left = live ? IntermissionState.secondsElapsed() : IntermissionState.secondsLeft();
        String time = String.format(Locale.ROOT, "%02d:%02d", left / 60, left % 60);
        float right = width - 48 * s;
        String label = live ? "SHIFT TIME" : "NEXT SHIFT BEGINS IN";
        MenuText.draw(g, label, right - MenuText.width(label, 14 * s, 0.24f), 60 * s, 14 * s, 0.24f, GREY);
        MenuText.draw(g, time, right - MenuText.width(time, 92 * s, 0.14f), 140 * s, 92 * s, 0.14f, WHITE);
    }

    private void drawButton(GuiGraphics g, float s, Id id, Box r, int mx, int my, IntermissionPayload d) {
        boolean on = enabled(id);
        boolean main = id == Id.READY;
        boolean small = id == Id.SYNDICATE || id == Id.OPTIONS || id == Id.DISCONNECT;
        boolean ready = d != null && d.myReady();
        int ink = !on ? DIM : main ? 0xFFFFFFFF : small ? 0xFFBDB7AC : BUTTON;
        if (on && r.has(mx, my)) g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), 0x14FFFFFF);
        if (main) {
            int bar = Math.max(2, Math.round(5 * s));
            g.fill(r.x(), r.y(), r.x() + bar, r.y() + r.h(), 0xFFFFFFFF);
            g.fill(r.x(), r.y() + r.h() - 2, r.x() + r.w(), r.y() + r.h(), 0xFFFFFFFF);
        } else {
            g.fill(r.x(), r.y() + r.h() - 1, r.x() + r.w(), r.y() + r.h(), on ? 0x38FFFFFF : 0x1CFFFFFF);
        }
        String label = switch (id) {
            case CHARACTER -> "CHARACTER";
            case JOBS -> "JOB PREFERENCES";
            case READY -> running() ? "JOIN ROUND" : ready ? "READY" : "READY UP";
            case SYNDICATE -> "SYNDICATE OPT-IN";
            case OPTIONS -> "OPTIONS";
            case DISCONNECT -> "DISCONNECT";
        };
        String right = switch (id) {
            case CHARACTER -> CharacterState.has() ? CharacterState.activeName().toUpperCase(Locale.ROOT) : "NONE";
            case SYNDICATE -> "UNAVAILABLE";
            case JOBS -> d == null ? "" : countSet(d) + " SET";
            case READY -> running() ? "" : ready ? "CLICK TO CANCEL" : "NOT READY";
            default -> "";
        };
        float em = main ? 34 * s : small ? 17 * s : 22 * s;
        float base = r.y() + r.h() / 2f + MenuText.CAP_HEIGHT * em / 2f;
        MenuText.draw(g, label, r.x() + (main ? 33 : 28) * s, base, em, 0.2f, ink);
        float re = 12 * s;
        MenuText.draw(g, right, r.x() + r.w() - 24 * s - MenuText.width(right, re, 0.2f), r.y() + r.h() / 2f + MenuText.CAP_HEIGHT * re / 2f, re, 0.2f, on ? (main ? WHITE : GREY) : DIM);
    }

    private static int countSet(IntermissionPayload d) {
        int n = 0;
        for (IntermissionPayload.Pref p : d.prefs()) if (p.level() > 0) n++;
        return n;
    }

    private void drawReady(GuiGraphics g, float s, IntermissionPayload d) {
        int x = Math.round(700 * s);
        int w = Math.round(540 * s);
        int ready = d == null ? 0 : d.ready().size();
        int crew = d == null ? 0 : d.connected();
        float he = 17 * s;
        MenuText.draw(g, running() ? "ON DUTY" : "READY", x + 4 * s, 310 * s, he, 0.18f, WHITE);
        String count = ready + " / " + crew;
        MenuText.draw(g, count, x + w - MenuText.width(count, 11 * s, 0.14f), 306 * s, 11 * s, 0.14f, 0xFFA9A399);
        g.fill(x, Math.round(324 * s), x + w, Math.round(324 * s) + 1, 0x80FFFFFF);
        if (d == null) return;
        int rowH = Math.round(30 * s);
        int top = Math.round(336 * s);
        int rows = Math.max(1, (Math.round(940 * s) - top) / rowH);
        if (d.ready().isEmpty()) {
            MenuText.draw(g, running() ? "NOBODY IS ON DUTY" : "NOBODY IS READY", x + 4 * s, top + 20 * s, 14 * s, 0.15f, DIM);
            return;
        }
        for (int i = 0; i < d.ready().size() && i < rows; i++) {
            IntermissionPayload.Ready r = d.ready().get(i);
            int y = top + i * rowH;
            boolean last = i == rows - 1 && d.ready().size() > rows;
            String text = last ? "+ " + (d.ready().size() - rows + 1) + " MORE" : (r.name() + " (" + r.job() + ")").toUpperCase(Locale.ROOT);
            MenuText.draw(g, text, x + 4 * s, y + rowH / 2f + MenuText.CAP_HEIGHT * 14 * s / 2f, 14 * s, 0.15f, last ? GREY : BUTTON);
            g.fill(x, y + rowH - 1, x + w, y + rowH, 0x24FFFFFF);
        }
    }

    private void drawChat(GuiGraphics g, float s) {
        Box c = chatBox;
        MenuText.draw(g, "LOBBY CHAT", c.x() + 4 * s, 310 * s, 17 * s, 0.18f, WHITE);
        String hint = chat.typing() ? "ENTER TO SEND" : "PRESS T OR / TO TYPE";
        MenuText.draw(g, hint, c.x() + c.w() - MenuText.width(hint, 11 * s, 0.14f), 306 * s, 11 * s, 0.14f, 0xFFA9A399);
        g.fill(c.x(), Math.round(324 * s), c.x() + c.w(), Math.round(324 * s) + 1, 0x80FFFFFF);
        box(g, c);
        box(g, inputBox);
    }

    private static void box(GuiGraphics g, Box b) {
        g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), 0x8C030509);
        int c = 0x38FFFFFF;
        g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + 1, c);
        g.fill(b.x(), b.y() + b.h() - 1, b.x() + b.w(), b.y() + b.h(), c);
        g.fill(b.x(), b.y(), b.x() + 1, b.y() + b.h(), c);
        g.fill(b.x() + b.w() - 1, b.y(), b.x() + b.w(), b.y() + b.h(), c);
    }
}
