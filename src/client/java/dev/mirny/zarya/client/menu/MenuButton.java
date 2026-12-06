package dev.mirny.zarya.client.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

final class MenuButton {
    private static final int TEXT_PAD = 28;

    final String label;
    int x;
    int y;
    final int w;
    final int h;
    final boolean primary;
    final float em;
    final Runnable action;
    float hover;
    boolean enabled = true;

    MenuButton(String label, int x, int y, int w, int h, boolean primary, Runnable action) {
        this(label, x, y, w, h, primary, primary ? 48f : 26f, action);
    }

    MenuButton(String label, int x, int y, int w, int h, boolean primary, float em, Runnable action) {
        this.label = label;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.primary = primary;
        this.em = em;
        this.action = action;
    }

    boolean contains(double vx, double vy) {
        return vx >= x && vx < x + w && vy >= y && vy < y + h;
    }

    void draw(GuiGraphics g) {
        float spacing = 0.28f;
        int lineH = primary ? 2 : 1;
        float dim = enabled ? 1f : 0.35f;
        float shown = enabled ? hover : 0f;
        int lineAlpha = Math.round(Mth.lerp(shown, primary ? 255f : 56f, 230f) * dim);
        g.fill(x, y + h - lineH, x + w, y + h, (lineAlpha << 24) | 0xFFFFFF);
        int bar = Math.round((primary ? 6f : 0f) + 4f * shown);
        if (bar > 0) g.fill(x, y, x + bar, y + h, (Math.round(255 * dim) << 24) | 0xFFFFFF);
        int base = primary ? 0xFFFFFF : 0xD9D4CB;
        MenuText.draw(g, label, x + TEXT_PAD, y + h / 2f + MenuText.CAP_HEIGHT * em / 2f, em, spacing,
                (Math.round(255 * dim) << 24) | mix(base, 0xFFFFFF, shown));
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(Mth.lerp(t, (a >> 16) & 255, (b >> 16) & 255));
        int gr = Math.round(Mth.lerp(t, (a >> 8) & 255, (b >> 8) & 255));
        int bl = Math.round(Mth.lerp(t, a & 255, b & 255));
        return (r << 16) | (gr << 8) | bl;
    }
}
