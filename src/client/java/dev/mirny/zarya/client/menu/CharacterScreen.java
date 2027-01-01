package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.client.model.ModelClient;
import dev.mirny.zarya.client.model.ModelClientCommands;
import dev.mirny.zarya.net.CharacterActionPayload;
import dev.mirny.zarya.net.CharacterPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class CharacterScreen extends Screen {
    private static final int WHITE = 0xFFF1EDE6;
    private static final int GREY = 0xFF8F8A80;
    private static final int BUTTON = 0xFFD9D4CB;
    private static final int DIM = 0xFF55524C;
    private static final int RED = 0xFFE5483C;
    private static final long ARM_MS = 3000;
    private static final int SLOT_ROWS = 12;
    private static final int MODEL_ROWS = 5;

    private enum Field { NONE, NAME, AGE, PRONOUNS, DESCRIPTION }

    record Box(int x, int y, int w, int h) {
        boolean has(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private final Screen parent;
    private final TextModel name = new TextModel(dev.mirny.zarya.access.CharacterSlot.NAME_MAX, c -> c >= 32 && c != 127);
    private final TextModel age = new TextModel(2, c -> c >= '0' && c <= '9');
    private final TextModel pronouns = new TextModel(dev.mirny.zarya.access.CharacterSlot.PRONOUNS_MAX, c -> c >= 32 && c != 127);
    private final TextModel description = new TextModel(dev.mirny.zarya.access.CharacterSlot.DESCRIPTION_MAX, c -> c >= 32 && c != 127);
    private Field focus = Field.NONE;
    private int loadedActive = -2;
    private String model = "";
    private boolean feminine;
    private String clicked;
    private String beforeClick;
    private int slotScroll;
    private int modelScroll;
    private long armedAt = -1;
    private String message = "";

    private Box nameBox, ageBox, pronounsBox, voiceBox, descBox, editorBox, jobsBox, deleteBox, backBox, slotsBox, modelsBox;

    public CharacterScreen(Screen parent) {
        super(Component.literal("Character"));
        this.parent = parent;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        ModelClientCommands.refreshChoices();
        ModelClient.takeRefused();
        PacketDistributor.sendToServer(CharacterActionPayload.of(CharacterActionPayload.Action.REFRESH, 0));
        load();
    }

    public void accept() {
        load();
    }

    private void load() {
        CharacterPayload p = CharacterState.get();
        if (p == null) return;
        if (!p.message().isEmpty()) message = p.message();
        if (p.active() != loadedActive) {
            loadedActive = p.active();
            armedAt = -1;
            if (p.active() >= 0) {
                name.set(p.name());
                age.set(String.valueOf(p.age()));
                pronouns.set(p.pronouns());
                description.set(p.description());
                model = p.model();
                feminine = p.feminine();
            } else {
                name.clear();
                age.set("30");
                pronouns.clear();
                description.clear();
                model = "";
                feminine = false;
            }
            clicked = null;
            ModelClient.pick(model, false);
        }
    }

    private void pick(String choice) {
        String wanted = model.equals(choice) ? "" : choice;
        if (wanted.length() > dev.mirny.zarya.access.CharacterSlot.MODEL_MAX) {
            message = "That model name is too long";
            return;
        }
        message = "";
        if (clicked == null) beforeClick = model;
        clicked = wanted;
        model = wanted;
        ModelClient.pick(model, true);
        commit();
    }

    private void checkRefused() {
        if (ModelClient.picking()) return;
        String refused = ModelClient.takeRefused();
        if (refused != null) {
            message = "Model not changed";
            if (refused.equals(clicked) && active()) {
                String wearing = ModelClient.wearing();
                model = wearing != null ? wearing : beforeClick;
                commit();
            }
        }
        clicked = null;
    }

    private float s() {
        return Theme.scale(height);
    }

    private void commit() {
        CharacterPayload p = CharacterState.get();
        if (p == null || p.active() < 0) return;
        int a;
        try {
            a = Integer.parseInt(age.text());
        } catch (NumberFormatException e) {
            a = p.age();
        }
        PacketDistributor.sendToServer(new CharacterActionPayload(CharacterActionPayload.Action.SAVE, p.active(), name.text(), a,
                pronouns.text(), description.text(), model, feminine));
    }

    private void select(int slot) {
        commit();
        PacketDistributor.sendToServer(CharacterActionPayload.of(CharacterActionPayload.Action.SELECT, slot));
    }

    private void back() {
        commit();
        Minecraft.getInstance().setScreen(parent);
    }

    private void layout() {
        float s = s();
        slotsBox = new Box(Math.round(32 * s), Math.round(306 * s), Math.round(320 * s), Math.round(50 * s) * SLOT_ROWS);
        nameBox = new Box(Math.round(392 * s), Math.round(262 * s), Math.round(420 * s), Math.round(80 * s));
        ageBox = new Box(Math.round(392 * s), Math.round(352 * s), Math.round(190 * s), Math.round(80 * s));
        pronounsBox = new Box(Math.round(612 * s), Math.round(352 * s), Math.round(200 * s), Math.round(80 * s));
        voiceBox = new Box(Math.round(392 * s), Math.round(442 * s), Math.round(420 * s), Math.round(80 * s));
        descBox = new Box(Math.round(392 * s), Math.round(546 * s), Math.round(420 * s), Math.round(390 * s));
        modelsBox = new Box(Math.round(1312 * s), Math.round(306 * s), Math.round(560 * s), Math.round(40 * s) * MODEL_ROWS);
        editorBox = new Box(Math.round(1312 * s), Math.round(526 * s), Math.round(560 * s), Math.round(50 * s));
        jobsBox = new Box(Math.round(1312 * s), Math.round(660 * s), Math.round(560 * s), Math.round(58 * s));
        deleteBox = new Box(Math.round(1312 * s), Math.round(730 * s), Math.round(560 * s), Math.round(58 * s));
        backBox = new Box(Math.round(1312 * s), Math.round(850 * s), Math.round(560 * s), Math.round(86 * s));
    }

    private boolean active() {
        CharacterPayload p = CharacterState.get();
        return p != null && p.active() >= 0;
    }

    private TextModel model(Field f) {
        return switch (f) {
            case NAME -> name;
            case AGE -> age;
            case PRONOUNS -> pronouns;
            case DESCRIPTION -> description;
            default -> null;
        };
    }

    private void setFocus(Field next) {
        if (focus != next && focus != Field.NONE) commit();
        focus = next;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        layout();
        if (slotsBox.has(mx, my)) {
            int row = (int) ((my - slotsBox.y()) / (slotsBox.h() / SLOT_ROWS)) + slotScroll;
            CharacterPayload p = CharacterState.get();
            if (p != null && row >= 0 && row < p.names().size() && row != p.active()) select(row);
            return true;
        }
        if (backBox.has(mx, my)) {
            back();
            return true;
        }
        if (!active()) return true;
        if (nameBox.has(mx, my)) setFocus(Field.NAME);
        else if (ageBox.has(mx, my)) setFocus(Field.AGE);
        else if (pronounsBox.has(mx, my)) setFocus(Field.PRONOUNS);
        else if (descBox.has(mx, my)) setFocus(Field.DESCRIPTION);
        else setFocus(Field.NONE);
        if (voiceBox.has(mx, my)) {
            boolean wanted = mx >= voiceBox.x() + voiceBox.w() / 2.0;
            if (wanted != feminine) {
                feminine = wanted;
                commit();
            }
        } else if (modelsBox.has(mx, my)) {
            List<String> choices = ModelClientCommands.choices();
            int row = (int) ((my - modelsBox.y()) / (modelsBox.h() / MODEL_ROWS)) + modelScroll;
            if (row >= 0 && row < choices.size()) {
                pick(choices.get(row));
            }
        } else if (editorBox.has(mx, my)) {
            commit();
            try {
                CpmEditor.open(this);
            } catch (ReflectiveOperationException | RuntimeException e) {
                message = "Model editor unavailable";
            }
        } else if (jobsBox.has(mx, my) && CharacterState.has()) {
            commit();
            Minecraft.getInstance().setScreen(new JobPreferencesScreen(this));
        } else if (deleteBox.has(mx, my)) {
            long now = System.currentTimeMillis();
            if (armedAt < 0) {
                armedAt = now;
            } else if (now - armedAt >= ARM_MS) {
                CharacterPayload p = CharacterState.get();
                armedAt = -1;
                if (p != null) PacketDistributor.sendToServer(CharacterActionPayload.of(CharacterActionPayload.Action.DELETE, p.active()));
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        layout();
        CharacterPayload p = CharacterState.get();
        if (slotsBox.has(mx, my) && p != null) {
            slotScroll = Math.max(0, Math.min(p.names().size() - SLOT_ROWS, slotScroll - (int) Math.signum(dy)));
            return true;
        }
        if (modelsBox.has(mx, my)) {
            modelScroll = Math.max(0, Math.min(Math.max(0, ModelClientCommands.choices().size() - MODEL_ROWS), modelScroll - (int) Math.signum(dy)));
            return true;
        }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        TextModel m = model(focus);
        if (m == null) return super.charTyped(c, mods);
        m.insert(String.valueOf(c));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        TextModel m = model(focus);
        if (m == null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                back();
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> setFocus(Field.NONE);
            case GLFW.GLFW_KEY_TAB -> setFocus(switch (focus) {
                case NAME -> Field.AGE;
                case AGE -> Field.PRONOUNS;
                case PRONOUNS -> Field.DESCRIPTION;
                default -> Field.NAME;
            });
            case GLFW.GLFW_KEY_BACKSPACE -> m.backspace();
            case GLFW.GLFW_KEY_DELETE -> m.delete();
            case GLFW.GLFW_KEY_LEFT -> m.left();
            case GLFW.GLFW_KEY_RIGHT -> m.right();
            case GLFW.GLFW_KEY_HOME -> m.home();
            case GLFW.GLFW_KEY_END -> m.end();
            case GLFW.GLFW_KEY_V -> {
                if (hasControlDown()) m.insert(Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\r\\n\\t]+", " "));
            }
            default -> {
            }
        }
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        Theme.drawBackground(g, width, height, 1f);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        layout();
        load();
        checkRefused();
        float s = s();
        CharacterPayload p = CharacterState.get();
        boolean on = active();
        MenuText.draw(g, "CHARACTER", 32 * s, 130 * s, Theme.HEADING_EM * s, Theme.HEADING_SPACING, WHITE);
        MenuText.draw(g, message.isEmpty() ? "SAVED AUTOMATICALLY" : message.toUpperCase(Locale.ROOT), 36 * s, 178 * s, 22 * s, 0.22f, message.isEmpty() ? GREY : RED);
        int left = IntermissionState.secondsLeft();
        String time = String.format(Locale.ROOT, "%02d:%02d", left / 60, left % 60);
        float right = width - 48 * s;
        String label = "NEXT SHIFT BEGINS IN";
        MenuText.draw(g, label, right - MenuText.width(label, 14 * s, 0.24f), 60 * s, 14 * s, 0.24f, GREY);
        MenuText.draw(g, time, right - MenuText.width(time, 92 * s, 0.14f), 140 * s, 92 * s, 0.14f, WHITE);
        drawSlots(g, s, p, mx, my);
        drawFields(g, s, on);
        drawPreview(g, s, mx, my, on);
        drawRight(g, s, on, mx, my);
    }

    private void header(GuiGraphics g, float s, int x, int w, String text, String note) {
        MenuText.draw(g, text, x + 4 * s, 272 * s, 17 * s, 0.18f, WHITE);
        if (!note.isEmpty()) MenuText.draw(g, note, x + w - MenuText.width(note, 11 * s, 0.14f), 268 * s, 11 * s, 0.14f, 0xFFA9A399);
        g.fill(x, Math.round(284 * s), x + w, Math.round(284 * s) + 1, 0x80FFFFFF);
    }

    private void drawSlots(GuiGraphics g, float s, CharacterPayload p, int mx, int my) {
        int count = 0;
        if (p != null) for (String n : p.names()) if (!n.equals("\u0000")) count++;
        header(g, s, Math.round(32 * s), Math.round(320 * s), "CHARACTERS", count + " / 20");
        if (p == null) return;
        int rowH = slotsBox.h() / SLOT_ROWS;
        for (int i = 0; i < SLOT_ROWS; i++) {
            int index = slotScroll + i;
            if (index >= p.names().size()) break;
            int y = slotsBox.y() + i * rowH;
            String n = p.names().get(index);
            boolean empty = n.equals("\u0000");
            boolean isActive = index == p.active();
            if (isActive) {
                g.fill(slotsBox.x(), y, slotsBox.x() + slotsBox.w(), y + rowH, 0x12FFFFFF);
                g.fill(slotsBox.x(), y, slotsBox.x() + Math.max(2, Math.round(4 * s)), y + rowH, 0xFFFFFFFF);
                g.fill(slotsBox.x(), y + rowH - 2, slotsBox.x() + slotsBox.w(), y + rowH, 0xFFFFFFFF);
            } else {
                if (slotsBox.has(mx, my) && my >= y && my < y + rowH) g.fill(slotsBox.x(), y, slotsBox.x() + slotsBox.w(), y + rowH, 0x0CFFFFFF);
                g.fill(slotsBox.x(), y + rowH - 1, slotsBox.x() + slotsBox.w(), y + rowH, 0x24FFFFFF);
            }
            String text = empty ? "EMPTY SLOT" : n.isBlank() ? "NEW CHARACTER" : n.toUpperCase(Locale.ROOT);
            float em = 14 * s;
            float base = y + rowH / 2f + MenuText.CAP_HEIGHT * em / 2f;
            MenuText.draw(g, text, slotsBox.x() + 20 * s, base, em, 0.15f, isActive ? 0xFFFFFFFF : empty ? DIM : BUTTON);
            String tag = isActive ? "ACTIVE" : String.valueOf(index + 1);
            float te = 11 * s;
            MenuText.draw(g, tag, slotsBox.x() + slotsBox.w() - MenuText.width(tag, te, 0.14f) - 2 * s, base, te, 0.14f, isActive ? WHITE : 0xFFA9A399);
        }
        if (p.names().size() > SLOT_ROWS) {
            String more = (slotScroll > 0 ? "SCROLL UP   " : "") + (slotScroll + SLOT_ROWS < p.names().size() ? "SCROLL FOR MORE" : "");
            MenuText.draw(g, more, slotsBox.x() + 4 * s, slotsBox.y() + slotsBox.h() + 28 * s, 11 * s, 0.14f, GREY);
        }
    }

    private void field(GuiGraphics g, float s, Box b, String label, TextModel m, Field f, boolean enabled) {
        float lab = 12 * s;
        MenuText.draw(g, label, b.x() + 4 * s, b.y() + 14 * s, lab, 0.22f, enabled ? GREY : DIM);
        float em = 22 * s;
        float base = b.y() + 58 * s;
        String text = m.text();
        float room = b.w() - 12 * s;
        String shown = text;
        while (shown.length() > 1 && MenuText.width(shown, em, 0.1f) > room) shown = shown.substring(1);
        MenuText.draw(g, shown, b.x() + 4 * s, base, em, 0.1f, enabled ? 0xFFFFFFFF : DIM);
        if (focus == f && enabled && (System.currentTimeMillis() / 530) % 2 == 0) {
            int cx = Math.round(b.x() + 4 * s + MenuText.width(shown, em, 0.1f));
            g.fill(cx, Math.round(base - 20 * s), cx + 2, Math.round(base + 6 * s), 0xFFFFFFFF);
        }
        int line = focus == f ? 0xB0FFFFFF : 0x4DFFFFFF;
        g.fill(b.x(), b.y() + Math.round(70 * s), b.x() + b.w(), b.y() + Math.round(70 * s) + 1, line);
    }

    private void drawFields(GuiGraphics g, float s, boolean on) {
        field(g, s, nameBox, "NAME", name, Field.NAME, on);
        field(g, s, ageBox, "AGE", age, Field.AGE, on);
        field(g, s, pronounsBox, "PRONOUNS", pronouns, Field.PRONOUNS, on);
        drawVoice(g, s, on);
        Box d = descBox;
        g.fill(d.x(), d.y(), d.x() + d.w(), d.y() + d.h(), 0x8C030509);
        int c = focus == Field.DESCRIPTION ? 0x90FFFFFF : 0x38FFFFFF;
        g.fill(d.x(), d.y(), d.x() + d.w(), d.y() + 1, c);
        g.fill(d.x(), d.y() + d.h() - 1, d.x() + d.w(), d.y() + d.h(), c);
        g.fill(d.x(), d.y(), d.x() + 1, d.y() + d.h(), c);
        g.fill(d.x() + d.w() - 1, d.y(), d.x() + d.w(), d.y() + d.h(), c);
        MenuText.draw(g, "DESCRIPTION", d.x() + 20 * s, d.y() + 30 * s, 12 * s, 0.22f, on ? GREY : DIM);
        float scale = Math.max(0.7f, 15 * s / 9f);
        int pad = Math.round(20 * s);
        int maxPx = Math.round((d.w() - 2 * pad) / scale);
        String text = description.text();
        List<int[]> lines = wrap(text, maxPx);
        int lineH = Math.round(12 * scale + 4);
        int top = d.y() + Math.round(48 * s);
        g.pose().pushPose();
        g.pose().translate(d.x() + pad, top, 0);
        g.pose().scale(scale, scale, 1f);
        int step = Math.round(lineH / scale);
        for (int i = 0; i < lines.size(); i++) {
            int[] r = lines.get(i);
            g.drawString(font, text.substring(r[0], r[1]), 0, i * step, on ? 0xFFD9D4CB : DIM, false);
        }
        if (focus == Field.DESCRIPTION && on && (System.currentTimeMillis() / 530) % 2 == 0) {
            int cur = description.cursor();
            int li = lines.size() - 1;
            for (int i = 0; i < lines.size(); i++) {
                if (cur >= lines.get(i)[0] && cur <= lines.get(i)[1] && (cur < lines.get(i)[1] || i == lines.size() - 1)) {
                    li = i;
                    break;
                }
            }
            int[] r = lines.isEmpty() ? new int[] {0, 0} : lines.get(li);
            int cx = font.width(text.substring(r[0], Math.min(Math.max(cur, r[0]), r[1])));
            g.fill(cx, li * step - 1, cx + 1, li * step + 10, 0xFFFFFFFF);
        }
        g.pose().popPose();
    }

    private void drawVoice(GuiGraphics g, float s, boolean on) {
        Box b = voiceBox;
        MenuText.draw(g, "VOICE", b.x() + 4 * s, b.y() + 14 * s, 12 * s, 0.22f, on ? GREY : DIM);
        int half = b.w() / 2;
        int gap = Math.round(10 * s);
        int line = b.y() + Math.round(70 * s);
        for (int i = 0; i < 2; i++) {
            int x = b.x() + i * (half + gap);
            int w = half - gap;
            boolean chosen = on && feminine == (i == 1);
            MenuText.draw(g, i == 0 ? "MASCULINE" : "FEMININE", x + 4 * s, b.y() + 52 * s, 18 * s, 0.15f, !on ? DIM : chosen ? 0xFFFFFFFF : GREY);
            g.fill(x, line - (chosen ? 1 : 0), x + w, line + 1, chosen ? 0xFFFFFFFF : 0x4DFFFFFF);
        }
    }

    private List<int[]> wrap(String text, int maxPx) {
        List<int[]> out = new ArrayList<>();
        int start = 0;
        int lastSpace = -1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ' ') lastSpace = i;
            if (font.width(text.substring(start, i + 1)) > maxPx) {
                int cut = lastSpace > start ? lastSpace + 1 : i;
                out.add(new int[] {start, cut});
                start = cut;
                lastSpace = -1;
            }
        }
        out.add(new int[] {start, text.length()});
        return out;
    }

    private void drawPreview(GuiGraphics g, float s, int mx, int my, boolean on) {
        int x = Math.round(852 * s);
        int w = Math.round(420 * s);
        header(g, s, x, w, "PREVIEW", "");
        int top = Math.round(306 * s);
        int h = Math.round(600 * s);
        g.fill(x, top, x + w, top + h, 0x40000000);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !on) return;
        boolean invisible = mc.player.isInvisible();
        mc.player.setInvisible(false);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, top, x + w, top + h, Math.round(h * 0.36f), 0.0625f, mx, my, mc.player);
        mc.player.setInvisible(invisible);
        String caption = name.text().toUpperCase(Locale.ROOT);
        MenuText.draw(g, caption, x + 4 * s, 922 * s, 11 * s, 0.14f, GREY);
    }

    private void button(GuiGraphics g, float s, Box b, String text, String note, boolean enabled, int ink, int mx, int my) {
        if (enabled && b.has(mx, my)) g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), 0x14FFFFFF);
        g.fill(b.x(), b.y() + b.h() - 1, b.x() + b.w(), b.y() + b.h(), enabled ? 0x8CFFFFFF : 0x1CFFFFFF);
        float em = 17 * s;
        float base = b.y() + b.h() / 2f + MenuText.CAP_HEIGHT * em / 2f;
        MenuText.draw(g, text, b.x() + 28 * s, base, em, 0.2f, enabled ? ink : DIM);
        if (!note.isEmpty()) {
            float ne = 12 * s;
            MenuText.draw(g, note, b.x() + b.w() - 24 * s - MenuText.width(note, ne, 0.2f), base, ne, 0.2f, enabled ? GREY : DIM);
        }
    }

    private void drawRight(GuiGraphics g, float s, boolean on, int mx, int my) {
        List<String> choices = ModelClientCommands.choices();
        header(g, s, modelsBox.x(), modelsBox.w(), "MODEL", choices.size() + " SAVED");
        int rowH = modelsBox.h() / MODEL_ROWS;
        for (int i = 0; i < MODEL_ROWS; i++) {
            int index = modelScroll + i;
            if (index >= choices.size()) break;
            String entry = choices.get(index);
            int y = modelsBox.y() + i * rowH;
            boolean selected = on && entry.equals(model);
            if (selected) {
                g.fill(modelsBox.x(), y, modelsBox.x() + modelsBox.w(), y + rowH, 0x12FFFFFF);
                g.fill(modelsBox.x(), y, modelsBox.x() + Math.max(2, Math.round(4 * s)), y + rowH, 0xFFFFFFFF);
                g.fill(modelsBox.x(), y + rowH - 2, modelsBox.x() + modelsBox.w(), y + rowH, 0xFFFFFFFF);
            } else {
                if (on && modelsBox.has(mx, my) && my >= y && my < y + rowH) g.fill(modelsBox.x(), y, modelsBox.x() + modelsBox.w(), y + rowH, 0x0CFFFFFF);
                g.fill(modelsBox.x(), y + rowH - 1, modelsBox.x() + modelsBox.w(), y + rowH, 0x24FFFFFF);
            }
            float em = 14 * s;
            float base = y + rowH / 2f + MenuText.CAP_HEIGHT * em / 2f;
            MenuText.draw(g, entry.toUpperCase(Locale.ROOT), modelsBox.x() + 22 * s, base, em, 0.15f, on ? (selected ? 0xFFFFFFFF : BUTTON) : DIM);
            if (selected) {
                float te = 11 * s;
                MenuText.draw(g, "SELECTED", modelsBox.x() + modelsBox.w() - MenuText.width("SELECTED", te, 0.14f) - 2 * s, base, te, 0.14f, WHITE);
            }
        }
        if (choices.isEmpty()) MenuText.draw(g, "NO SAVED MODELS", modelsBox.x() + 22 * s, modelsBox.y() + 26 * s, 14 * s, 0.15f, DIM);
        button(g, s, editorBox, "OPEN MODEL EDITOR", "OPENS CPM", true, BUTTON, mx, my);
        MenuText.draw(g, "YOU CANNOT CHANGE YOUR MODEL DURING THE ROUND.", editorBox.x() + 4 * s, editorBox.y() + editorBox.h() + 34 * s, 12 * s, 0.2f, GREY);
        button(g, s, jobsBox, "JOB PREFERENCES", "", CharacterState.has(), BUTTON, mx, my);
        drawDelete(g, s, on, mx, my);
        int bar = Math.max(2, Math.round(5 * s));
        Box b = backBox;
        if (b.has(mx, my)) g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), 0x14FFFFFF);
        g.fill(b.x(), b.y(), b.x() + bar, b.y() + b.h(), 0xFFFFFFFF);
        g.fill(b.x(), b.y() + b.h() - 2, b.x() + b.w(), b.y() + b.h(), 0xFFFFFFFF);
        float em = 28 * s;
        MenuText.draw(g, "SAVE AND BACK", b.x() + 33 * s, b.y() + b.h() / 2f + MenuText.CAP_HEIGHT * em / 2f, em, 0.2f, 0xFFFFFFFF);
    }

    private void drawDelete(GuiGraphics g, float s, boolean on, int mx, int my) {
        Box b = deleteBox;
        if (armedAt < 0) {
            button(g, s, b, "DELETE SLOT", "", on, BUTTON, mx, my);
            return;
        }
        long left = ARM_MS - (System.currentTimeMillis() - armedAt);
        boolean ready = left <= 0;
        g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), ready ? 0x30E5483C : 0x18E5483C);
        g.fill(b.x(), b.y() + b.h() - 1, b.x() + b.w(), b.y() + b.h(), RED);
        float em = 17 * s;
        float base = b.y() + b.h() / 2f + MenuText.CAP_HEIGHT * em / 2f;
        MenuText.draw(g, ready ? "CLICK AGAIN TO DELETE" : "DELETE SLOT", b.x() + 28 * s, base, em, 0.2f, RED);
        if (!ready) {
            String t = String.valueOf((int) Math.ceil(left / 1000.0));
            float ne = 17 * s;
            MenuText.draw(g, t, b.x() + b.w() - 24 * s - MenuText.width(t, ne, 0.2f), base, ne, 0.2f, RED);
        }
    }
}
