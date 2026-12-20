package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.chat.ChatCategory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ChatFeed {
    private static final int TEXT_X = 16;
    private static final int TEXT_WIDTH = 292;
    private static final int BACK_WIDTH = 320;
    private static final int BOTTOM = 46;
    private static final int LINE = 10;
    private static final int GAP = 1;
    private static final int MAX_ROWS = 12;
    private static final int BANDS = 20;
    private static final int BACK_TOP_PAD = 24;
    private static final int BACKING_MAX_ALPHA = 158;
    private static final int BAR = 0xFFFFFFFF;

    private static final Map<ChatEntry, List<FormattedCharSequence>> WRAPPED = new HashMap<>();
    private static int wrappedWidth;

    private ChatFeed() {
    }

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.CHAT)) event.setCanceled(true);
    }

    private static List<FormattedCharSequence> wrap(Font font, ChatEntry entry, float scale) {
        int width = Math.round(TEXT_WIDTH / scale);
        if (width != wrappedWidth || WRAPPED.size() > ChatLog.CAPACITY + 50) {
            WRAPPED.clear();
            wrappedWidth = width;
        }
        return WRAPPED.computeIfAbsent(entry, e -> font.split(ChatText.build(e, false), width));
    }

    private record Row(ChatEntry entry, List<FormattedCharSequence> lines, float scale, int height, float alpha) {
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (dev.mirny.zarya.client.RecordMode.hidden(mc) || mc.screen instanceof ChatScreen) return;
        List<ChatEntry> all = ChatLog.snapshot();
        if (all.isEmpty()) return;
        long now = System.currentTimeMillis();
        Font font = mc.font;
        List<Row> rows = new ArrayList<>();
        int used = 0;
        int rank = 0;
        for (int i = all.size() - 1; i >= 0 && used < MAX_ROWS; i--, rank++) {
            ChatEntry entry = all.get(i);
            float life = ChatLook.lifeAlpha(now - entry.arrivedMillis(), ChatSettings.visibleMillis());
            if (life <= 0F) break;
            float scale = entry.loud() ? ChatLook.LOUD_SCALE : 1F;
            List<FormattedCharSequence> lines = wrap(font, entry, scale);
            int count = Math.max(1, (int) Math.ceil(lines.size() * scale));
            if (used > 0 && used + count > MAX_ROWS) break;
            used += count;
            rows.add(new Row(entry, lines, scale, count * LINE + GAP, life * ChatLook.rankAlpha(rank)));
        }
        if (rows.isEmpty()) return;
        int total = 0;
        for (Row row : rows) total += row.height();
        int bottom = g.guiHeight() - BOTTOM;
        int top = bottom - total;
        drawBacking(g, top - BACK_TOP_PAD, bottom + 4, rows.get(0).alpha());
        int y = bottom;
        for (Row row : rows) {
            y -= row.height();
            drawRow(g, font, row, y + GAP);
        }
    }

    private static void drawBacking(GuiGraphics g, int top, int bottom, float newestAlpha) {
        int step = Math.max(1, BACK_WIDTH / BANDS);
        for (int i = 0; i < BANDS; i++) {
            float fall = i < BANDS * 0.7F ? 1F - 0.32F * (i / (BANDS * 0.7F)) : 0.68F * (1F - (i - BANDS * 0.7F) / (BANDS * 0.3F));
            int alpha = Math.round(BACKING_MAX_ALPHA * fall * newestAlpha * ChatSettings.backing());
            if (alpha <= 0) continue;
            g.fill(i * step, top, (i + 1) * step, bottom, (alpha << 24) | 0x020408);
        }
    }

    private static void drawRow(GuiGraphics g, Font font, Row row, int y) {
        int alpha = Math.round(255 * row.alpha());
        if (alpha <= 3) return;
        int colour = (alpha << 24) | 0xFFFFFF;
        if (row.entry().category() == ChatCategory.DATUM) {
            g.fill(TEXT_X - 7, y, TEXT_X - 6, y + Math.round(row.lines().size() * LINE * row.scale()), (alpha << 24) | (BAR & 0xFFFFFF));
        }
        g.pose().pushPose();
        g.pose().translate(TEXT_X, y, 0);
        g.pose().scale(row.scale(), row.scale(), 1F);
        int line = 0;
        for (FormattedCharSequence seq : row.lines()) {
            g.drawString(font, seq, 0, line * LINE, colour, true);
            line++;
        }
        g.pose().popPose();
    }
}
