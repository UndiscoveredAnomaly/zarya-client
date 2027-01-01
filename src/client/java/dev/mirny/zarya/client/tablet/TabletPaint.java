package dev.mirny.zarya.client.tablet;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

final class TabletPaint {
    static final int BG = 0xFF0A0805;
    static final int PAN = 0xFF16110A;
    static final int HDR = 0xFF241A0C;
    static final int LINE = 0xFFC99A3A;
    static final int DIM = 0xFF5E4718;
    static final int DIM2 = 0xFFA2833F;
    static final int TX = 0xFFF0E2BF;
    static final int FBG = 0xFF050301;
    static final int FV = 0xFFFFD27A;
    static final int OK = 0xFF7BD36A;
    static final int WARN = 0xFFFFB000;
    static final int AL = 0xFFFF4A2E;
    static final int BTN = 0xFF2A1F0E;
    static final int BTN_ON = 0xFF8A6420;
    static final int WATER = 0xFFD9A34A;

    record Hit(String id, int x, int y, int w, int h) {
    }

    final GuiGraphics g;
    final List<Hit> hits = new ArrayList<>();
    int mx = -1;
    int my = -1;

    TabletPaint(GuiGraphics g) {
        this.g = g;
    }

    private Font font() {
        return Minecraft.getInstance().font;
    }

    void rect(int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + h, c);
    }

    void outline(int x, int y, int w, int h, int t, int c) {
        rect(x, y, w, t, c);
        rect(x, y + h - t, w, t, c);
        rect(x, y, t, h, c);
        rect(x + w - t, y, t, h, c);
    }

    void line(float x0, float y0, float x1, float y1, float w, int c) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < 0.01F) return;
        float nx = -dy / length * w / 2;
        float ny = dx / length * w / 2;
        quad(x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, x0 - nx, y0 - ny, c);
    }

    void triangle(float[] a, float[] b, float[] c, int colour) {
        quad(a[0], a[1], b[0], b[1], c[0], c[1], c[0], c[1], colour);
    }

    void disc(float cx, float cy, float r, int c) {
        int steps = 20;
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            double b = (i + 1) * Math.PI * 2 / steps;
            quad(cx, cy, cx, cy, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, cx + (float) Math.cos(b) * r, cy + (float) Math.sin(b) * r, c);
        }
    }

    void ring(float cx, float cy, float r, float w, int c) {
        int steps = 28;
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            double b = (i + 1) * Math.PI * 2 / steps;
            line(cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, cx + (float) Math.cos(b) * r, cy + (float) Math.sin(b) * r, w, c);
        }
    }

    private void quad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int c) {
        float turn = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0) + (x2 - x0) * (y3 - y0) - (x3 - x0) * (y2 - y0);
        Matrix4f m = g.pose().last().pose();
        VertexConsumer out = g.bufferSource().getBuffer(RenderType.gui());
        float[][] v = {{x0, y0}, {x1, y1}, {x2, y2}, {x3, y3}};
        for (int i = 0; i < 4; i++) {
            float[] at = v[turn < 0 ? i : 3 - i];
            out.addVertex(m, at[0], at[1], 0).setColor(c);
        }
    }

    int width(String s, float px) {
        return (int) (font().width(Component.literal(s).withStyle(ChatFormatting.BOLD)) * px / 8f);
    }

    void text(String s, int x, int y, float px, int c) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        float k = px / 8f;
        g.pose().scale(k, k, 1);
        g.drawString(font(), Component.literal(s).withStyle(ChatFormatting.BOLD), 0, 0, c, false);
        g.pose().popPose();
    }

    void right(String s, int xr, int y, float px, int c) {
        text(s, xr - width(s, px), y, px, c);
    }

    void centre(String s, int cx, int y, float px, int c) {
        text(s, cx - width(s, px) / 2, y, px, c);
    }

    boolean over(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    void block(String title, int x, int y, int w, int h) {
        rect(x, y, w, h, PAN);
        outline(x, y, w, h, 2, DIM);
        rect(x + 2, y + 2, w - 4, 22, HDR);
        text(title, x + 10, y + 6, 13, LINE);
    }

    void field(String label, int x, int y, int w, int h, String value, String unit, int style, float px) {
        text(label, x, y - 20, 12, DIM2);
        int fill = style == 2 ? AL : FBG;
        int edge = style == 2 ? AL : style == 1 ? WARN : DIM;
        rect(x, y, w, h, fill);
        outline(x, y, w, h, style == 1 ? 4 : 2, edge);
        int col = style == 2 ? 0xFFFFFFFF : style == 1 ? WARN : style == 3 ? OK : FV;
        int ux = x + w - 14;
        if (!unit.isEmpty()) {
            right(unit, ux, y + h / 2 - 2, 15, style == 2 ? 0xFFFFFFFF : DIM2);
            ux -= width(unit, 15) + 10;
        }
        right(value, ux, y + (h - (int) (px * 1.1f)) / 2 + 1, px, col);
    }

    void row(String label, String value, int col, int x, int y, int w) {
        text(label, x, y + 6, 13, DIM2);
        right(value, x + w, y + 3, 17, col);
        rect(x, y + 28, w, 1, DIM);
    }

    void bar(int x, int y, int w, double frac, int n, int col, double limit) {
        int cell = w / n;
        for (int i = 0; i < n; i++) {
            boolean on = (i + 0.5) / n <= frac;
            rect(x + i * cell, y, cell - 2, 16, on ? col : PAN);
            if (!on) outline(x + i * cell, y, cell - 2, 16, 1, DIM);
        }
        if (limit >= 0) rect((int) (x + limit * n * cell) - 1, y - 4, 3, 24, WARN);
    }

    void button(String id, String label, int x, int y, int w, int h, int mode, float px) {
        boolean enabled = mode != 2;
        int bg = mode == 1 ? BTN_ON : enabled && over(x, y, w, h) ? 0xFF3A2A10 : BTN;
        rect(x, y, w, h, bg);
        outline(x, y, w, h, 2, mode == 3 ? WARN : enabled ? (mode == 1 ? LINE : DIM) : DIM);
        int ink = mode == 3 ? WARN : enabled ? TX : DIM;
        centre(label, x + w / 2, y + (h - (int) (px * 1.1f)) / 2 + 1, px, ink);
        if (enabled) hits.add(new Hit(id, x, y, w, h));
    }

    void stat(String s, int xr, int y, int col) {
        int w = 88;
        rect(xr - w, y, w, 22, col);
        centre(s, xr - w / 2, y + 5, 12, col == AL ? 0xFFFFFFFF : 0xFF111111);
    }

    String hit(int x, int y) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (x >= h.x && x < h.x + h.w && y >= h.y && y < h.y + h.h) return h.id;
        }
        return null;
    }

    static String n0(double v) {
        return String.format(Locale.ROOT, "%,.0f", v);
    }

    static String clock(int seconds) {
        return (seconds / 60) + ":" + String.format(Locale.ROOT, "%02d", seconds % 60);
    }
}
