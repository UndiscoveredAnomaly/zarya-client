package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public final class ChatLogView {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BAR = 0xFFFFFFFF;
    private static final int NOTCH_LINES = 3;

    public record Frame(int left, int top, int right, int bottom, int textX, int textWidth, float scale, int lineHeight,
                        int entryGap, int barOffset, int barWidth) {
    }

    private record Line(FormattedCharSequence text, float scale, int height, boolean bar) {
    }

    private final Predicate<ChatEntry> filter;
    private final List<Line> lines = new ArrayList<>();
    private Frame frame = new Frame(0, 0, 0, 0, 0, 0, 1F, 10, 1, 5, 1);
    private Frame builtFrame;
    private int builtRevision = -1;
    private int contentHeight;
    private int scroll;

    public ChatLogView(Predicate<ChatEntry> filter) {
        this.filter = filter;
    }

    public void frame(Frame next) {
        frame = next;
    }

    public void refresh() {
        builtRevision = -1;
    }

    private void rebuild(Font font) {
        int revision = ChatLog.revision();
        if (revision == builtRevision && frame.equals(builtFrame)) return;
        builtRevision = revision;
        builtFrame = frame;
        lines.clear();
        contentHeight = 0;
        for (ChatEntry entry : ChatLog.snapshot()) {
            if (!filter.test(entry)) continue;
            float loud = entry.loud() ? ChatLook.LOUD_SCALE : 1F;
            float scale = frame.scale() * loud;
            int height = Math.round(frame.lineHeight() * loud);
            boolean bar = entry.category() == ChatCategory.DATUM;
            for (FormattedCharSequence seq : font.split(ChatText.build(entry, true), Math.round(frame.textWidth() / scale))) {
                lines.add(new Line(seq, scale, height, bar));
                contentHeight += height;
            }
            contentHeight += frame.entryGap();
            lines.add(new Line(FormattedCharSequence.EMPTY, 1F, frame.entryGap(), false));
        }
    }

    private int viewHeight() {
        return frame.bottom() - frame.top();
    }

    private int maxScroll() {
        return Math.max(0, contentHeight - viewHeight());
    }

    private void scrollTo(int value) {
        scroll = Mth.clamp(value, 0, maxScroll());
    }

    public void scrollNotches(double notches) {
        scrollTo(scroll + (int) Math.round(notches * NOTCH_LINES * frame.lineHeight()));
    }

    public void page(int direction) {
        scrollTo(scroll + direction * (viewHeight() - frame.lineHeight()));
    }

    public void toNewest() {
        scroll = 0;
    }

    public void render(GuiGraphics g, Font font) {
        rebuild(font);
        scrollTo(scroll);
        int top = frame.top();
        int bottom = frame.bottom();
        g.enableScissor(frame.left(), top, frame.right(), bottom);
        int y = bottom - contentHeight + scroll;
        for (Line line : lines) {
            if (y + line.height() >= top && y <= bottom && line.text() != FormattedCharSequence.EMPTY) {
                if (line.bar()) {
                    int x = frame.textX() - frame.barOffset();
                    g.fill(x, y, x + frame.barWidth(), y + line.height(), BAR);
                }
                g.pose().pushPose();
                g.pose().translate(frame.textX(), y, 0);
                g.pose().scale(line.scale(), line.scale(), 1F);
                g.drawString(font, line.text(), 0, 0, WHITE, true);
                g.pose().popPose();
            }
            y += line.height();
        }
        g.disableScissor();
        int max = maxScroll();
        if (max > 0) {
            int track = bottom - top;
            int thumb = Math.max(12, track * track / (track + max));
            int thumbTop = top + (track - thumb) * (max - scroll) / max;
            int x = frame.right() - 5;
            g.fill(x, top, x + 2, bottom, 0x1AFFFFFF);
            g.fill(x, thumbTop, x + 2, thumbTop + thumb, 0x8CFFFFFF);
        }
    }

    public Style styleAt(Font font, double mouseX, double mouseY) {
        int top = frame.top();
        int bottom = frame.bottom();
        if (mouseX < frame.left() || mouseX > frame.right() || mouseY < top || mouseY > bottom) return null;
        int y = bottom - contentHeight + scroll;
        for (Line line : lines) {
            if (mouseY >= y && mouseY < y + line.height()) {
                if (line.text() == FormattedCharSequence.EMPTY) return null;
                int x = (int) Math.floor((mouseX - frame.textX()) / line.scale());
                if (x < 0) return null;
                return font.getSplitter().componentStyleAtWidth(line.text(), x);
            }
            y += line.height();
        }
        return null;
    }
}
