package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.MedicalSupply;
import dev.mirny.zarya.net.DrapePayload;
import dev.mirny.zarya.net.DrapesPayload;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class DrapesScreen extends Screen {
    private static final int WIDTH = 240;
    private static final int HEIGHT = 184;
    private static final int ROW = 15;
    private static final int ROWS = 7;
    private static final int[][] FIGURE = {{12, 0, 24, 24}, {12, 25, 24, 36}, {37, 25, 11, 36}, {0, 25, 11, 36}, {24, 62, 12, 36}, {12, 62, 11, 36}};
    private static final String[] PARTS = {"HEAD", "CHEST", "LEFT ARM", "RIGHT ARM", "LEFT LEG", "RIGHT LEG"};
    private static final int[] HURT = {0xFF46464A, 0xFFE0AA3C, 0xFFD6282A};
    private static final int BACK = 0xF20E0E12;
    private static final int EDGE = 0xFFC9A585;
    private static final int TITLE = 0xFFD8B08C;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int SOFT = 0xFFC8C8CC;
    private static final int DIM = 0xFF7C7C84;
    private static final int RULE = 0xFF5A4C40;
    private static final int PICKED = 0xFF3A3028;
    private static final int BUTTON = 0xFF8A6420;
    private static final int OFF = 0xFF1C1A20;
    private static final int OFF_EDGE = 0xFF3A3640;
    private static final int COVERED = 0xFFE0605C;

    private DrapesPayload view;
    private int part;
    private String picked = "";
    private int scroll;

    public DrapesScreen(DrapesPayload view) {
        super(Component.literal("Surgical Drapes"));
        this.view = view;
        select(view.selected());
    }

    int patient() {
        return view.patient();
    }

    void update(DrapesPayload now) {
        view = now;
    }

    private DrapesPayload.Part current() {
        return view.parts().get(part);
    }

    private void select(int next) {
        part = Math.max(0, Math.min(view.parts().size() - 1, next));
        List<DrapesPayload.Choice> choices = current().choices();
        picked = choices.stream().anyMatch(c -> c.id().equals(current().chosen())) ? current().chosen() : choices.isEmpty() ? "" : choices.getFirst().id();
        scroll = 0;
    }

    private boolean offered() {
        return current().choices().stream().anyMatch(c -> c.id().equals(picked));
    }

    private boolean enabled() {
        return current().draped() || !current().covered() && offered();
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left();
        int y = top();
        g.fill(x, y, x + WIDTH, y + HEIGHT, BACK);
        g.renderOutline(x, y, WIDTH, HEIGHT, EDGE);
        g.pose().pushPose();
        g.pose().translate(x + 10, y + 8, 0);
        g.pose().scale(1.25F, 1.25F, 1);
        g.drawString(font, "SURGICAL DRAPES", 0, 0, TITLE, false);
        g.pose().popPose();
        String name = font.plainSubstrByWidth(view.name().toUpperCase(java.util.Locale.ROOT), 76);
        g.drawString(font, name, x + WIDTH - 10 - font.width(name), y + 10, TEXT, false);
        g.fill(x + 10, y + 23, x + WIDTH - 10, y + 24, RULE);
        figure(g, x, y);
        g.drawString(font, "PROCEDURE", x + 74, y + 28, DIM, false);
        rows(g, x, y);
        button(g, x, y);
    }

    private void figure(GuiGraphics g, int x, int y) {
        for (int i = 0; i < FIGURE.length && i < view.parts().size(); i++) {
            int[] box = FIGURE[i];
            int bx = x + 14 + box[0];
            int by = y + 38 + box[1];
            g.fill(bx, by, bx + box[2], by + box[3], HURT[Math.max(0, Math.min(2, view.parts().get(i).hurt()))]);
            if (i == part) g.renderOutline(bx, by, box[2], box[3], TEXT);
        }
        g.drawString(font, PARTS[part], x + 38 - font.width(PARTS[part]) / 2, y + 143, TEXT, false);
    }

    private void rows(GuiGraphics g, int x, int y) {
        List<DrapesPayload.Choice> choices = current().choices();
        if (choices.isEmpty()) {
            g.drawString(font, "Nothing to operate on", x + 74, y + 41, DIM, false);
            return;
        }
        for (int i = scroll; i < choices.size() && i < scroll + ROWS; i++) {
            DrapesPayload.Choice choice = choices.get(i);
            int ry = y + 38 + (i - scroll) * ROW;
            boolean on = choice.id().equals(picked);
            if (on) {
                g.fill(x + 74, ry, x + WIDTH - 14, ry + ROW - 1, PICKED);
                g.fill(x + 74, ry, x + 75, ry + ROW - 1, TEXT);
            }
            g.drawString(font, font.plainSubstrByWidth(choice.label(), WIDTH - 94), x + 79, ry + 3, on ? TEXT : SOFT, false);
        }
        if (choices.size() > ROWS) {
            int track = ROWS * ROW - 1;
            int thumb = track * ROWS / choices.size();
            int at = y + 38 + (track - thumb) * scroll / (choices.size() - ROWS);
            g.fill(x + WIDTH - 11, y + 38, x + WIDTH - 9, y + 38 + track, OFF_EDGE);
            g.fill(x + WIDTH - 11, at, x + WIDTH - 9, at + thumb, EDGE);
        }
    }

    private void button(GuiGraphics g, int x, int y) {
        int by = y + HEIGHT - 28;
        boolean covered = current().covered() && !current().draped();
        boolean on = enabled();
        g.fill(x + 10, by, x + WIDTH - 10, by + 19, on ? BUTTON : OFF);
        g.renderOutline(x + 10, by, WIDTH - 20, 19, on ? EDGE : OFF_EDGE);
        g.renderItem(new ItemStack(ZaryaMod.MEDICAL_ITEMS.get(MedicalSupply.SURGICAL_DRAPES).get()), x + 18, by + 1);
        String text = current().draped() ? "CANCEL PROCEDURE" : covered ? PARTS[part] + " COVERED" : "DRAPE " + PARTS[part];
        g.drawString(font, text, x + WIDTH / 2 - font.width(text) / 2, by + 6, covered ? COVERED : on ? TEXT : DIM, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        int x = left();
        int y = top();
        for (int i = 0; i < FIGURE.length && i < view.parts().size(); i++) {
            int[] box = FIGURE[i];
            if (within(mouseX, mouseY, x + 14 + box[0], y + 38 + box[1], box[2], box[3])) {
                select(i);
                return true;
            }
        }
        List<DrapesPayload.Choice> choices = current().choices();
        for (int i = scroll; i < choices.size() && i < scroll + ROWS; i++) {
            if (!within(mouseX, mouseY, x + 74, y + 38 + (i - scroll) * ROW, WIDTH - 88, ROW)) continue;
            picked = choices.get(i).id();
            return true;
        }
        if (enabled() && within(mouseX, mouseY, x + 10, y + HEIGHT - 28, WIDTH - 20, 19)) {
            send(!current().draped());
            return true;
        }
        return false;
    }

    private void send(boolean drape) {
        PacketDistributor.sendToServer(new DrapePayload(view.patient(), part, picked, drape));
    }

    private static boolean within(double px, double py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int most = Math.max(0, current().choices().size() - ROWS);
        scroll = Math.max(0, Math.min(most, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
