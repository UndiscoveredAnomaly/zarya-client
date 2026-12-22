package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.mixin.client.ChatScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public final class ZaryaChatScreen extends ChatScreen {
    private static final int PANEL_WIDTH = 350;
    private static final int PANEL_HEIGHT = 310;
    private static final int MARGIN_LEFT = 16;
    private static final int MARGIN_BOTTOM = 2;
    private static final int TAB_HEIGHT = 22;
    private static final int INPUT_HEIGHT = 24;
    private static final int PAD = 12;
    private static final int LINE = 10;
    private static final int SCROLL_STEP = 30;
    private static final int PANEL_BG = 0xD6030509;
    private static final int BORDER = 0x2EFFFFFF;
    private static final int RULE = 0x33FFFFFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int LABEL = 0xFF8F8A80;
    private static final int BAR = 0xFFFFFFFF;

    private record Line(FormattedCharSequence text, float scale, int height, boolean bar) {
    }

    private final List<Line> lines = new ArrayList<>();
    private int contentHeight;
    private int builtRevision = -1;
    private int builtWidth = -1;
    private int scroll;
    private int px;
    private int py;
    private int pw;
    private int ph;

    public ZaryaChatScreen(String initial) {
        super(initial);
    }

    @Override
    protected void init() {
        super.init();
        layout();
    }

    private void layout() {
        pw = Math.min(PANEL_WIDTH, width - MARGIN_LEFT - 8);
        ph = Math.min(PANEL_HEIGHT, height - MARGIN_BOTTOM - 16);
        px = MARGIN_LEFT;
        py = height - MARGIN_BOTTOM - ph;
        input.setBordered(false);
        input.setHeight(12);
        input.setY(py + ph - INPUT_HEIGHT + (INPUT_HEIGHT - 12) / 2);
    }

    private int logTop() {
        return py + TAB_HEIGHT + 5;
    }

    private int logBottom() {
        return py + ph - INPUT_HEIGHT - 4;
    }

    private int innerWidth() {
        return pw - 2 * PAD - 6;
    }

    private void rebuild() {
        int revision = ChatLog.revision();
        int inner = innerWidth();
        if (revision == builtRevision && inner == builtWidth) return;
        builtRevision = revision;
        builtWidth = inner;
        lines.clear();
        contentHeight = 0;
        Font font = this.font;
        for (ChatEntry entry : ChatLog.snapshot()) {
            float scale = entry.loud() ? ChatLook.LOUD_SCALE : 1F;
            int rowHeight = Math.round(LINE * scale);
            boolean bar = entry.category() == ChatCategory.DATUM;
            for (FormattedCharSequence seq : font.split(ChatText.build(entry, true), Math.round(inner / scale))) {
                lines.add(new Line(seq, scale, rowHeight, bar));
                contentHeight += rowHeight;
            }
            contentHeight += 1;
            lines.add(new Line(FormattedCharSequence.EMPTY, 1F, 1, false));
        }
    }

    private int maxScroll() {
        return Math.max(0, contentHeight - (logBottom() - logTop()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        rebuild();
        scroll = Mth.clamp(scroll, 0, maxScroll());
        g.fill(px, py, px + pw, py + ph, PANEL_BG);
        g.fill(px, py, px + pw, py + 1, BORDER);
        g.fill(px, py + ph - 1, px + pw, py + ph, BORDER);
        g.fill(px, py, px + 1, py + ph, BORDER);
        g.fill(px + pw - 1, py, px + pw, py + ph, BORDER);
        drawTab(g);
        drawLog(g);
        drawInputRow(g, mouseX, mouseY, partialTick);
        Style hover = styleAt(mouseX, mouseY);
        if (hover != null && hover.getHoverEvent() != null) g.renderComponentHoverEffect(font, hover, mouseX, mouseY);
    }

    private void drawTab(GuiGraphics g) {
        String label = "ALL";
        int textY = py + 8;
        g.pose().pushPose();
        g.pose().translate(px + PAD, textY, 0);
        g.pose().scale(0.85F, 0.85F, 1F);
        g.drawString(font, label, 0, 0, WHITE, false);
        g.pose().popPose();
        int w = Math.round(font.width(label) * 0.85F);
        g.fill(px + PAD, py + TAB_HEIGHT - 2, px + PAD + w, py + TAB_HEIGHT - 1, BAR);
        g.fill(px, py + TAB_HEIGHT - 1, px + pw, py + TAB_HEIGHT, RULE);
    }

    private void drawLog(GuiGraphics g) {
        int top = logTop();
        int bottom = logBottom();
        g.enableScissor(px, top, px + pw, bottom);
        int y = bottom - contentHeight + scroll;
        for (Line line : lines) {
            if (y + line.height() >= top && y <= bottom && line.text() != FormattedCharSequence.EMPTY) {
                if (line.bar()) g.fill(px + PAD - 5, y, px + PAD - 4, y + line.height(), BAR);
                g.pose().pushPose();
                g.pose().translate(px + PAD, y, 0);
                g.pose().scale(line.scale(), line.scale(), 1F);
                g.drawString(font, line.text(), 0, 0, WHITE, true);
                g.pose().popPose();
            }
            y += line.height();
        }
        g.disableScissor();
        int max = maxScroll();
        if (max > 0) {
            int track = bottom - top;
            int thumb = Math.max(12, track * track / (track + max));
            int thumbTop = top + (track - thumb) * (max - scroll) / max;
            int x = px + pw - 5;
            g.fill(x, top, x + 2, bottom, 0x1AFFFFFF);
            g.fill(x, thumbTop, x + 2, thumbTop + thumb, 0x8CFFFFFF);
        }
    }

    private void drawInputRow(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int rowTop = py + ph - INPUT_HEIGHT;
        g.fill(px, rowTop, px + pw, rowTop + 1, RULE);
        ChatMode.Label mode = ChatMode.of(input.getValue());
        int labelY = rowTop + (INPUT_HEIGHT - 8) / 2;
        float labelScale = 0.8F;
        g.pose().pushPose();
        g.pose().translate(px + PAD, labelY, 0);
        g.pose().scale(labelScale, labelScale, 1F);
        g.drawString(font, mode.text(), 0, 0, 0xFF000000 | mode.colour(), false);
        g.pose().popPose();
        int labelRight = px + PAD + Math.round(font.width(mode.text()) * labelScale) + 10;
        String hint = "; RADIO   # WHISPER   ( LOOC   [ OOC   @ EMOTE";
        float hintScale = 0.7F;
        int hintWidth = Math.round(font.width(hint) * hintScale);
        int hintX = px + pw - PAD - hintWidth;
        g.pose().pushPose();
        g.pose().translate(hintX, labelY + 1, 0);
        g.pose().scale(hintScale, hintScale, 1F);
        g.drawString(font, hint, 0, 0, LABEL, false);
        g.pose().popPose();
        input.setX(labelRight);
        input.setWidth(Math.max(40, hintX - labelRight - 8));
        input.render(g, mouseX, mouseY, partialTick);
        ((ChatScreenAccessor) (Object) this).zarya$suggestions().render(g, mouseX, mouseY);
    }

    private Style styleAt(double mouseX, double mouseY) {
        int top = logTop();
        int bottom = logBottom();
        if (mouseX < px || mouseX > px + pw || mouseY < top || mouseY > bottom) return null;
        int y = bottom - contentHeight + scroll;
        for (Line line : lines) {
            if (mouseY >= y && mouseY < y + line.height()) {
                if (line.text() == FormattedCharSequence.EMPTY) return null;
                int x = (int) Math.floor((mouseX - (px + PAD)) / line.scale());
                if (x < 0) return null;
                return font.getSplitter().componentStyleAtWidth(line.text(), x);
            }
            y += line.height();
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Style style = styleAt(mouseX, mouseY);
            if (style != null && style.getClickEvent() != null && handleComponentClicked(style)) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double step = Mth.clamp(scrollY, -1.0, 1.0);
        if (((ChatScreenAccessor) (Object) this).zarya$suggestions().mouseScrolled(step)) return true;
        scroll = Mth.clamp(scroll + (int) Math.round(step * SCROLL_STEP), 0, maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        if (key == GLFW.GLFW_KEY_PAGE_UP) {
            scroll = Mth.clamp(scroll + (logBottom() - logTop()) - LINE, 0, maxScroll());
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_DOWN) {
            scroll = Mth.clamp(scroll - (logBottom() - logTop()) + LINE, 0, maxScroll());
            return true;
        }
        return super.keyPressed(key, scancode, modifiers);
    }
}
