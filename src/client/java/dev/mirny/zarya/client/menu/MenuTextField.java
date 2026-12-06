package dev.mirny.zarya.client.menu;

import java.util.function.IntPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

final class MenuTextField {
    static final int HEIGHT = 52;
    private static final float EM = 26f;
    private static final float LABEL_EM = 19f;
    private static final float SPACING = 0.04f;
    private static final String BULLET = "•";

    final String label;
    final TextModel model;
    final boolean secret;
    int x;
    int y;
    int w;

    MenuTextField(String label, int maxLength, IntPredicate allowed, boolean secret) {
        this.label = label;
        this.model = new TextModel(maxLength, allowed);
        this.secret = secret;
    }

    boolean contains(double vx, double vy) {
        return vx >= x && vx < x + w && vy >= y - 24 && vy < y + HEIGHT;
    }

    void draw(GuiGraphics g, boolean focused, boolean enabled, boolean reveal, int rightPad, long nowMs) {
        float dim = enabled ? 1f : 0.4f;
        int alphaMask = Math.round(255 * dim) << 24;
        MenuText.draw(g, label, x, y - 10, LABEL_EM, 0.22f, alphaMask | 0x8F8A80);

        String shown = secret && !reveal ? BULLET.repeat(model.length()) : model.text();
        float visible = w - 16 - rightPad;
        float[] advance = MenuText.advances(shown, EM, SPACING);
        int cursor = model.cursor();
        float beforeCursor = 0;
        for (int i = 0; i < cursor; i++) beforeCursor += advance[i];

        int start = 0;
        while (start < cursor && beforeCursor > visible) {
            beforeCursor -= advance[start];
            start++;
        }
        int end = cursor;
        float used = beforeCursor;
        while (end < shown.length() && used + advance[end] <= visible) {
            used += advance[end];
            end++;
        }
        float baseline = y + HEIGHT / 2f + MenuText.CAP_HEIGHT * EM / 2f;
        MenuText.draw(g, shown.substring(start, end), x + 8, baseline, EM, SPACING, alphaMask | 0xF1EDE6);
        if (focused && enabled && (nowMs / 530) % 2 == 0) {
            int caret = Math.round(x + 8 + beforeCursor);
            g.fill(caret, y + 10, caret + 2, y + HEIGHT - 10, 0xFFFFFFFF);
        }

        int lineAlpha = focused && enabled ? 230 : 70;
        g.fill(x, y + HEIGHT - 1, x + w, y + HEIGHT, (lineAlpha << 24) | 0xFFFFFF);
        if (focused && enabled) g.fill(x, y + HEIGHT - 3, x + 3, y + HEIGHT, 0xFFFFFFFF);
    }

    boolean charTyped(char c) {
        return model.insert(String.valueOf(c));
    }

    boolean keyPressed(int key, int modifiers) {
        boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE:
                model.backspace();
                return true;
            case GLFW.GLFW_KEY_DELETE:
                model.delete();
                return true;
            case GLFW.GLFW_KEY_LEFT:
                model.left();
                return true;
            case GLFW.GLFW_KEY_RIGHT:
                model.right();
                return true;
            case GLFW.GLFW_KEY_HOME:
                model.home();
                return true;
            case GLFW.GLFW_KEY_END:
                model.end();
                return true;
            case GLFW.GLFW_KEY_V:
                if (!ctrl) return false;
                model.insert(Minecraft.getInstance().keyboardHandler.getClipboard());
                return true;
            default:
                return false;
        }
    }
}
