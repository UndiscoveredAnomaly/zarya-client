package dev.mirny.zarya.client.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

final class MenuText {
    static final float CAP_HEIGHT = 0.72f;
    private static final float BASE = 64f;
    private static final float BASELINE_OFFSET = 7f;
    private static final Style STYLE = Style.EMPTY.withFont(ResourceLocation.fromNamespaceAndPath("zarya", "menu"));

    private MenuText() {
    }

    static float width(String text, float em, float spacing) {
        Font font = Minecraft.getInstance().font;
        float k = em / BASE;
        float total = 0;
        for (int i = 0; i < text.length(); i++) {
            total += font.width(Component.literal(String.valueOf(text.charAt(i))).withStyle(STYLE)) * k + spacing * em;
        }
        return total;
    }

    static float[] advances(String text, float em, float spacing) {
        Font font = Minecraft.getInstance().font;
        float k = em / BASE;
        float[] out = new float[text.length()];
        for (int i = 0; i < out.length; i++) {
            out[i] = font.width(Component.literal(String.valueOf(text.charAt(i))).withStyle(STYLE)) * k + spacing * em;
        }
        return out;
    }

    static void draw(GuiGraphics g, String text, float x, float baseline, float em, float spacing, int color) {
        Font font = Minecraft.getInstance().font;
        float k = em / BASE;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, baseline, 0);
        pose.scale(k, k, 1);
        float cx = 0;
        for (int i = 0; i < text.length(); i++) {
            Component c = Component.literal(String.valueOf(text.charAt(i))).withStyle(STYLE);
            g.drawString(font, c, Math.round(cx), -(int) BASELINE_OFFSET, color, false);
            cx += font.width(c) + spacing * BASE;
        }
        pose.popPose();
    }
}
