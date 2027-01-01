package dev.mirny.zarya.client.menu;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Mth;

public final class Theme {
    static final float DESIGN_HEIGHT = 1006f;
    static final int CREAM = 0xF1EDE6;
    static final int LABEL = 0x8F8A80;
    static final int BUTTON = 0xD9D4CB;
    static final int LIST_WASH = 0xB3000000;
    static final float HEADING_EM = 92f;
    static final float HEADING_SPACING = 0.2f;

    private static final MenuBackground BACKGROUND = new MenuBackground();
    private static final Map<AbstractWidget, float[]> HOVER = new WeakHashMap<>();
    private static final Map<AbstractWidget, Boolean> PRIMARY = new WeakHashMap<>();

    private Theme() {
    }

    public static boolean applies(Screen screen) {
        return screen != null && !(screen instanceof AbstractContainerScreen) && !(screen instanceof ZaryaTitleScreen);
    }

    public static boolean paintsBackground(Screen screen) {
        return applies(screen) && !(screen instanceof DeathScreen);
    }

    static float scale(int guiHeight) {
        return guiHeight / DESIGN_HEIGHT;
    }

    public static void drawBackground(GuiGraphics g, int width, int height) {
        if (Minecraft.getInstance().level == null) BACKGROUND.render(g, width, height);
        else MenuBackground.renderOverGame(g, width, height);
    }

    static void drawBackground(GuiGraphics g, int width, int height, float alpha) {
        BACKGROUND.render(g, width, height, alpha);
    }

    static void heading(GuiGraphics g, int height, String text, String sub) {
        float s = scale(height);
        MenuText.draw(g, text, 32 * s, 130 * s, HEADING_EM * s, HEADING_SPACING, 0xFF000000 | CREAM);
        if (sub != null) MenuText.draw(g, sub, 36 * s, 178 * s, 22 * s, 0.22f, 0xFF000000 | LABEL);
    }

    public static void markPrimary(AbstractWidget widget) {
        PRIMARY.put(widget, Boolean.TRUE);
    }

    private static float hover(AbstractWidget w, boolean on) {
        float[] state = HOVER.computeIfAbsent(w, k -> new float[] {0f, System.nanoTime()});
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - (long) state[1]) / 1_000_000_000f);
        state[1] = now;
        state[0] = Mth.clamp(state[0] + (on ? 1 : -1) * dt * 8f, 0f, 1f);
        return state[0];
    }

    public static void drawButton(GuiGraphics g, AbstractWidget w) {
        boolean primary = PRIMARY.containsKey(w);
        float shown = w.isActive() ? hover(w, w.isHoveredOrFocused()) : 0f;
        float dim = w.isActive() ? 1f : 0.35f;
        int x = w.getX();
        int y = w.getY();
        int h = w.getHeight();
        int width = w.getWidth();
        int lineH = primary ? 2 : 1;
        int lineAlpha = Math.round(Mth.lerp(shown, primary ? 255f : 56f, 230f) * dim);
        g.fill(x, y + h - lineH, x + width, y + h, (lineAlpha << 24) | 0xFFFFFF);
        int bar = Math.round((primary ? Math.max(2f, h * 0.06f) : 0f) + Math.max(1f, h * 0.05f) * shown);
        if (bar > 0) g.fill(x, y, x + bar, y + h, (Math.round(255 * dim) << 24) | 0xFFFFFF);
        float em = Math.max(8f, h * (primary ? 0.36f : 0.34f));
        int base = primary ? 0xFFFFFF : BUTTON;
        int color = (Math.round(255 * dim) << 24) | mix(base, 0xFFFFFF, shown);
        String label = label(w);
        float pad = Math.max(5f, h * 0.36f);
        float spacing = fit(label, em, width - 2 * pad);
        while (em > 6f && MenuText.width(label, em, spacing) > width - 2 * pad) em -= 0.5f;
        MenuText.draw(g, label, x + pad, y + h / 2f + MenuText.CAP_HEIGHT * em / 2f, em, spacing, color);
    }

    public static void drawSlider(GuiGraphics g, AbstractWidget w, double value) {
        float shown = w.isActive() ? hover(w, w.isHoveredOrFocused()) : 0f;
        float dim = w.isActive() ? 1f : 0.35f;
        int x = w.getX();
        int y = w.getY();
        int width = w.getWidth();
        int h = w.getHeight();
        float pad = Math.max(5f, h * 0.36f);
        float em = Math.max(8f, h * 0.3f);
        String label = label(w);
        float spacing = fit(label, em, width - 2 * pad);
        while (em > 6f && MenuText.width(label, em, spacing) > width - 2 * pad) em -= 0.5f;
        int color = (Math.round(255 * dim) << 24) | mix(LABEL, CREAM, shown);
        MenuText.draw(g, label, x + pad, y + h * 0.45f, em, spacing, color);
        int lineY = y + h - Math.max(3, Math.round(h * 0.16f));
        int left = Math.round(x + pad);
        int right = Math.round(x + width - pad);
        g.fill(left, lineY, right, lineY + 1, (Math.round(60 * dim) << 24) | 0xFFFFFF);
        int handle = left + Math.round((float) ((right - left) * value));
        g.fill(left, lineY - 1, handle, lineY + 2, (Math.round(255 * dim) << 24) | 0xFFFFFF);
        int half = Math.max(1, Math.round(h * 0.05f));
        g.fill(handle - half, lineY - Math.round(h * 0.12f), handle + half, lineY + Math.round(h * 0.12f) + 1,
                (Math.round(255 * dim) << 24) | 0xFFFFFF);
    }

    private static String label(AbstractWidget w) {
        String text = w.getMessage().getString().toUpperCase(Locale.ROOT).trim();
        while (text.endsWith("...") || text.endsWith("\u2026")) text = text.substring(0, text.length() - (text.endsWith("...") ? 3 : 1)).trim();
        return text;
    }

    private static float fit(String label, float em, float room) {
        float spacing = 0.2f;
        while (spacing > 0.08f && MenuText.width(label, em, spacing) > room) spacing -= 0.02f;
        return spacing;
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(Mth.lerp(t, (a >> 16) & 255, (b >> 16) & 255));
        int gr = Math.round(Mth.lerp(t, (a >> 8) & 255, (b >> 8) & 255));
        int bl = Math.round(Mth.lerp(t, a & 255, b & 255));
        return (r << 16) | (gr << 8) | bl;
    }
}
