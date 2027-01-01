package dev.mirny.zarya.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class VirtualScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable run) {
    }

    private final int vw;
    private final int vh;
    private final List<Hit> hits = new ArrayList<>();
    protected GuiGraphics g;
    private float k = 1;
    private float ox;
    private float oy;
    protected int mx;
    protected int my;

    VirtualScreen(int vw, int vh) {
        super(Component.empty());
        this.vw = vw;
        this.vh = vh;
    }

    protected abstract void draw();

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        g = graphics;
        k = Math.min(width * 0.94F / vw, height * 0.94F / vh);
        ox = (width - vw * k) / 2;
        oy = (height - vh * k) / 2;
        mx = virtualX(mouseX);
        my = virtualY(mouseY);
        hits.clear();
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(k, k, 1);
        draw();
        g.pose().popPose();
    }

    protected int virtualX(double x) {
        return (int) ((x - ox) / k);
    }

    protected int virtualY(double y) {
        return (int) ((y - oy) / k);
    }

    protected void clip(int x, int y, int w, int h) {
        g.enableScissor((int) (ox + x * k), (int) (oy + y * k), (int) Math.ceil(ox + (x + w) * k), (int) Math.ceil(oy + (y + h) * k));
    }

    protected void unclip() {
        g.disableScissor();
    }

    protected void rect(int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + h, c);
    }

    protected void frame(int x, int y, int w, int h, int thick, int c) {
        rect(x, y, w, thick, c);
        rect(x, y + h - thick, w, thick, c);
        rect(x, y, thick, h, c);
        rect(x + w - thick, y, thick, h, c);
    }

    protected int width(String s, float px) {
        return (int) Math.ceil(font.width(s) * px / 8);
    }

    protected void text(String s, int x, int y, float px, int c) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(px / 8, px / 8, 1);
        g.drawString(font, s, 0, 0, c, false);
        g.pose().popPose();
    }

    protected void fit(String s, int x, int y, float px, int c, int room) {
        int wide = width(s, px);
        float used = wide > room ? px * room / wide : px;
        text(s, x, (int) (y + (px - used) / 2), used, c);
    }

    protected void right(String s, int x, int y, float px, int c) {
        text(s, x - width(s, px), y, px, c);
    }

    protected void centre(String s, int x, int y, float px, int c) {
        text(s, x - width(s, px) / 2, y, px, c);
    }

    protected List<String> wrap(String s, float px, int room) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : s.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (width(next, px) > room && !line.isEmpty()) {
                out.add(line);
                line = word;
            } else {
                line = next;
            }
        }
        if (!line.isEmpty()) out.add(line);
        return out;
    }

    protected boolean over(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    protected boolean button(int x, int y, int w, int h, boolean on, Runnable run) {
        if (on) hits.add(new Hit(x, y, w, h, run));
        return on && over(x, y, w, h);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int vx = virtualX(x);
        int vy = virtualY(y);
        for (Hit hit : List.copyOf(hits)) {
            if (vx < hit.x || vx >= hit.x + hit.w || vy < hit.y || vy >= hit.y + hit.h) continue;
            hit.run.run();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
