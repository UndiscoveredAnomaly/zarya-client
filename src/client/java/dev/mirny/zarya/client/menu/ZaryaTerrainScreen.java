package dev.mirny.zarya.client.menu;

import net.minecraft.client.gui.GuiGraphics;

final class ZaryaTerrainScreen {
    private ZaryaTerrainScreen() {
    }

    static void draw(GuiGraphics g, int width, int height) {
        Theme.drawBackground(g, width, height, 1f);
        g.fill(0, 0, width, height, 0x8C000000);
        float s = Theme.scale(height);
        String title = "PROJECT ZARYA";
        float titleEm = 64 * s;
        MenuText.draw(g, title, (width - MenuText.width(title, titleEm, 0.2f)) / 2f, height * 0.47f, titleEm, 0.2f, 0xFF000000 | Theme.CREAM);
        String label = "LOADING TERRAIN";
        float labelEm = 22 * s;
        MenuText.draw(g, label, (width - MenuText.width(label, labelEm, 0.22f)) / 2f, height * 0.47f + 50 * s, labelEm, 0.22f, 0xFF000000 | Theme.LABEL);
        int half = Math.round(220 * s);
        int y = Math.round(height * 0.47f + 86 * s);
        g.fill(width / 2 - half, y, width / 2 + half, y + 2, 0x3CFFFFFF);
        long t = System.currentTimeMillis();
        float phase = (t % 1600L) / 1600f;
        int seg = Math.round(half * 0.5f);
        int start = Math.round(-seg + phase * (2 * half + seg));
        int from = Math.max(0, start);
        int to = Math.min(2 * half, start + seg);
        if (to > from) g.fill(width / 2 - half + from, y - 1, width / 2 - half + to, y + 3, 0xFFFFFFFF);
    }
}
