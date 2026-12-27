package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.mixin.client.ChatScreenAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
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
    private static final int PANEL_BG = 0xD6030509;
    private static final int BORDER = 0x2EFFFFFF;
    private static final int RULE = 0x33FFFFFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int LABEL = 0xFF8F8A80;
    private static final int BAR = 0xFFFFFFFF;

    private final ChatLogView log = new ChatLogView(entry -> true);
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
        log.frame(new ChatLogView.Frame(px, logTop(), px + pw, logBottom(), px + PAD, pw - 2 * PAD - 6, 1F, LINE, 1, 5, 1));
    }

    private int logTop() {
        return py + TAB_HEIGHT + 5;
    }

    private int logBottom() {
        return py + ph - INPUT_HEIGHT - 4;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(px, py, px + pw, py + ph, PANEL_BG);
        g.fill(px, py, px + pw, py + 1, BORDER);
        g.fill(px, py + ph - 1, px + pw, py + ph, BORDER);
        g.fill(px, py, px + 1, py + ph, BORDER);
        g.fill(px + pw - 1, py, px + pw, py + ph, BORDER);
        drawTab(g);
        log.render(g, font);
        drawInputRow(g, mouseX, mouseY, partialTick);
        Style hover = log.styleAt(font, mouseX, mouseY);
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Style style = log.styleAt(font, mouseX, mouseY);
            if (style != null && style.getClickEvent() != null && handleComponentClicked(style)) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double step = Mth.clamp(scrollY, -1.0, 1.0);
        if (((ChatScreenAccessor) (Object) this).zarya$suggestions().mouseScrolled(step)) return true;
        log.scrollNotches(step);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        if (key == GLFW.GLFW_KEY_PAGE_UP) {
            log.page(1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_DOWN) {
            log.page(-1);
            return true;
        }
        return super.keyPressed(key, scancode, modifiers);
    }
}
