package dev.mirny.zarya.client.comms;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.net.CommsBannerPayload;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CommsBanner {
    private static final float W = 1500;
    private static final float H = 172;
    private static final float K = 0.3F;
    private static final float OFF = H * K;
    private static final float BAND = 16;
    private static final float PERIOD = 44;
    private static final float LABEL = 450;
    private static final float FLOW_MS = 1400;
    private static final long SLIDE_MS = 380;
    private static final int BODY = 0xFF0B0B0C;
    private static final int STRIPE_DARK = 0xFF0A0A0A;
    private static final Deque<CommsBannerPayload> QUEUE = new ArrayDeque<>();

    private static CommsBannerPayload current;
    private static long startedAt;

    private CommsBanner() {
    }

    public static void add(CommsBannerPayload banner) {
        QUEUE.addLast(banner);
    }

    public static void clear() {
        QUEUE.clear();
        current = null;
    }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "comms_banner"), CommsBanner::draw);
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        if (current != null && now - startedAt >= current.ticks() * 50L) current = null;
        if (current == null && !QUEUE.isEmpty()) {
            current = QUEUE.pollFirst();
            startedAt = now;
            if (!current.alert()) mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.ANNOUNCEMENT.get(), 1.0F));
        }
        if (current == null || dev.mirny.zarya.client.RecordMode.hidden(mc) || mc.level == null) return;
        long age = now - startedAt;
        long total = current.ticks() * 50L;
        float slide = 1;
        if (age < SLIDE_MS) slide = ease(age / (float) SLIDE_MS);
        else if (total - age < SLIDE_MS) slide = ease((total - age) / (float) SLIDE_MS);
        float s = (float) mc.getWindow().getWidth() / 1920F / (float) mc.getWindow().getGuiScale();
        float x0 = (mc.getWindow().getGuiScaledWidth() / s - W) / 2;
        float y0 = 18 - (1 - slide) * (H + 40);
        g.pose().pushPose();
        g.pose().scale(s, s, 1F);
        g.pose().translate(x0, y0, 0);
        paint(g, mc.font, current, now);
        g.pose().popPose();
    }

    private static float ease(float t) {
        float c = Math.max(0, Math.min(1, t));
        return 1 - (1 - c) * (1 - c) * (1 - c);
    }

    private static float left(float y) {
        return OFF * (1 - (y + 0.5F) / H);
    }

    private static float right(float y) {
        return W - OFF * ((y + 0.5F) / H);
    }

    private static void span(GuiGraphics g, int y, float a, float b, int col) {
        if (b - a < 0.5F) return;
        g.fill(Math.round(a), y, Math.round(b), y + 1, col);
    }

    private static void paint(GuiGraphics g, Font font, CommsBannerPayload b, long now) {
        int c = 0xFF000000 | b.rgb();
        int ink = b.alert() ? textOn(b.rgb()) : 0xFF0A1018;
        float shift = (now % (long) FLOW_MS) / FLOW_MS * PERIOD;
        for (int y = 0; y < (int) H; y++) {
            float xl = left(y);
            float xr = right(y);
            span(g, y, xl, xr, BODY);
            boolean band = y < BAND || y >= H - BAND;
            if (band) {
                float phase = ((-y + shift) % PERIOD + PERIOD) % PERIOD;
                for (float k = -PERIOD; k < W + PERIOD; k += PERIOD) {
                    float a = k + phase;
                    span(g, y, Math.max(a, xl), Math.min(a + PERIOD / 2, xr), c);
                    span(g, y, Math.max(a + PERIOD / 2, xl), Math.min(a + PERIOD, xr), STRIPE_DARK);
                }
            }
            span(g, y, xl, LABEL - OFF * ((y + 0.5F) / H), c);
        }
        String small = b.alert() ? "ALERT CODE" : "FROM";
        g.pose().pushPose();
        g.pose().translate(84, 50, 0);
        g.pose().scale(1.5F, 1.5F, 1F);
        g.drawString(font, small, 0, 0, (ink & 0x00FFFFFF) | 0xCC000000, false);
        g.pose().popPose();
        String big = b.alert() ? b.label() : b.label().toUpperCase(Locale.ROOT);
        float bigScale = Math.min(b.alert() ? 5.2F : 3.6F, 330F / Math.max(1, font.width(big)));
        g.pose().pushPose();
        g.pose().translate(84, 74 + (5.2F - bigScale) * 3, 0);
        g.pose().scale(bigScale, bigScale, 1F);
        g.drawString(font, big, 0, 0, ink, false);
        g.pose().popPose();

        float bodyScale = 1.8F;
        List<FormattedCharSequence> lines = font.split(Component.literal(b.text().toUpperCase(Locale.ROOT)), Math.round(900 / bodyScale));
        int shown = Math.min(5, lines.size());
        float subH = b.sub().isEmpty() ? 0 : 26;
        float total = subH + shown * 25;
        float y = BAND + (H - 2 * BAND - total) / 2;
        if (!b.sub().isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(LABEL + 34, y + 2, 0);
            g.pose().scale(1.5F, 1.5F, 1F);
            g.drawString(font, b.sub().toUpperCase(Locale.ROOT), 0, 0, c, false);
            g.pose().popPose();
            y += subH;
        }
        for (int i = 0; i < shown; i++) {
            g.pose().pushPose();
            g.pose().translate(LABEL + 34, y + i * 25, 0);
            g.pose().scale(bodyScale, bodyScale, 1F);
            g.drawString(font, lines.get(i), 0, 0, 0xFFEEEEEE, false);
            g.pose().popPose();
        }
    }

    private static int textOn(int rgb) {
        int r = rgb >> 16 & 0xFF;
        int gr = rgb >> 8 & 0xFF;
        int bl = rgb & 0xFF;
        return (r * 299 + gr * 587 + bl * 114) / 1000 > 140 ? 0xFF101010 : 0xFFFFFFFF;
    }
}
