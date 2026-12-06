package dev.mirny.zarya.client.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class MenuBackground {
    private static final int IMAGE_WIDTH = 1920;
    private static final int IMAGE_HEIGHT = 1006;
    private static final int SCRIM_WIDTH = 998;
    private static final long HOLD_MS = 14000;
    private static final long FADE_MS = 2500;
    private static final ResourceLocation[] IMAGES = {
            texture("catwalk"), texture("corridor"), texture("singularity"), texture("reactor")};
    private static final ResourceLocation SCRIM = texture("scrim_left");
    private static final ResourceLocation SCRIM_RIGHT = texture("scrim_right");

    private final int first = new Random().nextInt(IMAGES.length);
    private final long start = System.currentTimeMillis();

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("zarya", "textures/gui/menu/" + name + ".png");
    }

    void render(GuiGraphics g, int width, int height) {
        render(g, width, height, 1f);
    }

    static void renderOverGame(GuiGraphics g, int width, int height) {
        g.fill(0, 0, width, height, 0x73000000);
        float s = height / (float) IMAGE_HEIGHT;
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, 0.85f);
        g.blit(SCRIM, 0, 0, Math.round(SCRIM_WIDTH * s), height, 0, 0, SCRIM_WIDTH, 1, SCRIM_WIDTH, 1);
        g.setColor(1f, 1f, 1f, 1f);
    }

    void render(GuiGraphics g, int width, int height, float alpha) {
        long t = System.currentTimeMillis() - start;
        int index = (int) ((first + t / HOLD_MS) % IMAGES.length);
        long phase = t % HOLD_MS;
        float fade = Mth.clamp((phase - (HOLD_MS - FADE_MS)) / (float) FADE_MS, 0f, 1f);
        drawImage(g, IMAGES[index], width, height, alpha);
        if (fade > 0f) drawImage(g, IMAGES[(index + 1) % IMAGES.length], width, height, fade * alpha);

        float s = height / (float) IMAGE_HEIGHT;
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(SCRIM, 0, 0, Math.round(SCRIM_WIDTH * s), height, 0, 0, SCRIM_WIDTH, 1, SCRIM_WIDTH, 1);
        g.setColor(1f, 1f, 1f, 1f);
        int scrimWidth = Math.round(SCRIM_WIDTH * s);
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, 0.7f * alpha);
        g.blit(SCRIM_RIGHT, width - scrimWidth, 0, scrimWidth, height, 0, 0, SCRIM_WIDTH, 1, SCRIM_WIDTH, 1);
        g.setColor(1f, 1f, 1f, 1f);
        g.fillGradient(0, Math.round(height * 0.7f), width, height, 0x00000000, Math.round(0x73 * alpha) << 24);
    }

    private static void drawImage(GuiGraphics g, ResourceLocation image, int width, int height, float alpha) {
        float screenAspect = width / (float) height;
        float imageAspect = IMAGE_WIDTH / (float) IMAGE_HEIGHT;
        int srcW = IMAGE_WIDTH;
        int srcH = IMAGE_HEIGHT;
        if (screenAspect > imageAspect) srcH = Math.round(IMAGE_WIDTH / screenAspect);
        else srcW = Math.round(IMAGE_HEIGHT * screenAspect);
        float u = (IMAGE_WIDTH - srcW) / 2f;
        float v = (IMAGE_HEIGHT - srcH) / 2f;
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(image, 0, 0, width, height, u, v, srcW, srcH, IMAGE_WIDTH, IMAGE_HEIGHT);
        g.setColor(1f, 1f, 1f, 1f);
    }
}
