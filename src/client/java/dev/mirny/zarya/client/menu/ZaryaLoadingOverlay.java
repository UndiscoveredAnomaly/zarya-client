package dev.mirny.zarya.client.menu;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;

public final class ZaryaLoadingOverlay extends LoadingOverlay {
    private final Minecraft mc;
    private final ReloadInstance reload;
    private final Consumer<Optional<Throwable>> onFinish;
    private final boolean fadeIn;
    private float progress;
    private long fadeOutStart = -1L;
    private long fadeInStart = -1L;

    public ZaryaLoadingOverlay(Minecraft mc, ReloadInstance reload, Consumer<Optional<Throwable>> onFinish, boolean fadeIn) {
        super(mc, reload, onFinish, fadeIn);
        this.mc = mc;
        this.reload = reload;
        this.onFinish = onFinish;
        this.fadeIn = fadeIn;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int width = g.guiWidth();
        int height = g.guiHeight();
        long now = Util.getMillis();
        if (fadeIn && fadeInStart == -1L) fadeInStart = now;
        float out = fadeOutStart > -1L ? (now - fadeOutStart) / 1000f : -1f;
        float in = fadeInStart > -1L ? (now - fadeInStart) / 500f : -1f;
        float alpha;
        if (out >= 1f) {
            if (mc.screen != null) mc.screen.render(g, 0, 0, partialTick);
            alpha = 1f - Mth.clamp(out - 1f, 0f, 1f);
        } else if (fadeIn) {
            if (mc.screen != null && in < 1f) mc.screen.render(g, mouseX, mouseY, partialTick);
            alpha = Mth.clamp(in, 0f, 1f);
        } else {
            alpha = 1f;
        }
        progress = Mth.clamp(progress * 0.95f + reload.getActualProgress() * 0.05f, 0f, 1f);
        if (alpha > 0.01f) draw(g, width, height, alpha);
        if (out >= 2f) mc.setOverlay(null);
        if (fadeOutStart == -1L && reload.isDone() && (!fadeIn || in >= 2f)) {
            try {
                reload.checkExceptions();
                onFinish.accept(Optional.empty());
            } catch (Throwable t) {
                onFinish.accept(Optional.of(t));
            }
            fadeOutStart = Util.getMillis();
            if (mc.screen != null) mc.screen.init(mc, width, height);
        }
    }

    private void draw(GuiGraphics g, int width, int height, float alpha) {
        Theme.drawBackground(g, width, height, alpha);
        g.fill(0, 0, width, height, Math.round(0x8C * alpha) << 24);
        float s = Theme.scale(height);
        int a = Math.round(255 * alpha) << 24;
        String title = "PROJECT ZARYA";
        float titleEm = 64 * s;
        MenuText.draw(g, title, (width - MenuText.width(title, titleEm, 0.2f)) / 2f, height * 0.47f, titleEm, 0.2f, a | Theme.CREAM);
        String label = "LOADING RESOURCES";
        float labelEm = 22 * s;
        MenuText.draw(g, label, (width - MenuText.width(label, labelEm, 0.22f)) / 2f, height * 0.47f + 50 * s, labelEm, 0.22f, a | Theme.LABEL);
        int half = Math.round(220 * s);
        int y = Math.round(height * 0.47f + 86 * s);
        g.fill(width / 2 - half, y, width / 2 + half, y + 2, (Math.round(60 * alpha) << 24) | 0xFFFFFF);
        g.fill(width / 2 - half, y - 1, width / 2 - half + Math.round(2 * half * progress), y + 3, a | 0xFFFFFF);
    }
}
