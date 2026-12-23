package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.Grade;
import dev.mirny.zarya.common.ShiftEndTimeline;
import dev.mirny.zarya.common.ShiftResult;
import dev.mirny.zarya.net.ShiftContinuePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ShiftEndScreen extends Screen {
    private static final ResourceLocation TREFOIL = ResourceLocation.fromNamespaceAndPath("zarya", "textures/gui/trefoil.png");
    private static final int WHITE = 0xFFE8EEF4;
    private static final int GREY = 0xFF8895A3;
    private static final int RED = 0xFFFF3B30;
    private static final int GREEN = 0xFF5CE08A;
    private static final int AMBER = 0xFFFFB347;

    private final ShiftResult result;
    private final List<String> crew;
    private final List<ShiftResult.Line> lines = new ArrayList<>();
    private final ShiftEndTimeline timeline;
    private final boolean destroyed;
    private long openedNanos = System.nanoTime();
    private double skipped;
    private boolean sounded;

    public ShiftEndScreen(ShiftResult result, List<String> crew) {
        super(Component.literal("Shift " + result.number()));
        this.result = result;
        this.crew = crew;
        for (ShiftResult.Line line : result.lines()) {
            if (line.dollars() != 0) lines.add(line);
        }
        this.timeline = new ShiftEndTimeline(crew.size(), lines.size());
        this.destroyed = result.grade().destroyed();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private double now() {
        return (System.nanoTime() - openedNanos) / 1e9 + skipped;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        double t = now();
        if (timeline.done(t)) {
            PacketDistributor.sendToServer(new ShiftContinuePayload());
            onClose();
            return true;
        }
        skipped += Math.max(0, timeline.doneAt() - t);
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        double t = now();
        int a = (int) Math.round(timeline.black(t) * 255);
        g.fill(0, 0, width, height, a << 24);
        int cx = width / 2;
        if (timeline.creditsVisible(t)) renderCredits(g, t, cx);
        else if (t >= timeline.creditsEnd()) renderResult(g, t, cx);
    }

    private void renderCredits(GuiGraphics g, double t, int cx) {
        int fade = (int) Math.round(timeline.creditsFade(t) * 255);
        if (fade <= 4) return;
        int argb = fade << 24;
        int y = height / 2 - 20 - crew.size() * 6;
        if (timeline.creditsHeading(t)) {
            drawCentered(g, "PROJECT ZARYA", cx, y, 2F, GREY & 0xFFFFFF | argb);
            drawCentered(g, "SHIFT " + result.number() + " CREW", cx, y + 22, 1F, GREY & 0xFFFFFF | argb);
        }
        int shown = timeline.creditsShown(t);
        for (int i = 0; i < shown; i++) {
            drawCentered(g, crew.get(i), cx, y + 50 + i * 12, 1F, WHITE & 0xFFFFFF | argb);
        }
    }

    private void renderResult(GuiGraphics g, double t, int cx) {
        int top = Math.max(16, height / 2 - 100);
        drawCentered(g, destroyed ? "FACILITY DESTROYED" : "SHIFT " + result.number() + " COMPLETE", cx, top,
                2F, destroyed ? RED : GREEN);
        double p = timeline.countProgress(t);
        long shown = Math.round(result.total() * p);
        drawCentered(g, ShiftResult.money(shown), cx, top + 36, 3F, shown < 0 ? RED : WHITE);
        if (timeline.gradeShown(t)) {
            if (!sounded) {
                sounded = true;
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.shiftGrade(result.grade()).get(), 1F));
            }
            drawCentered(g, "GRADE", cx, top + 74, 1F, GREY);
            if (result.grade() == Grade.NUKE) g.blit(TREFOIL, cx - 24, top + 86, 48, 48, 0, 0, 128, 128, 128, 128);
            else drawCentered(g, result.grade().letter, cx, top + 86, 6F, gradeColour(result.grade()));
        }
        int y = top + 140;
        int n = timeline.linesShown(t);
        for (int i = 0; i < n; i++) {
            ShiftResult.Line line = lines.get(i);
            String left = line.label();
            String right = ShiftResult.money(line.dollars());
            int w = Math.min(width - 40, 260);
            g.drawString(font, left, cx - w / 2, y, GREY, false);
            g.drawString(font, right, cx + w / 2 - font.width(right), y, line.dollars() < 0 ? RED : WHITE, false);
            y += 11;
        }
        if (n >= lines.size() && timeline.gradeShown(t)) {
            String budget = "BUDGET  " + ShiftResult.money(result.budget());
            drawCentered(g, budget, cx, y + 8, 1F, AMBER);
        }
        if (timeline.done(t) && (int) (t * 1.6) % 2 == 0) {
            drawCentered(g, "CLICK TO CONTINUE", cx, height - 28, 1F, GREY);
        }
    }

    private void drawCentered(GuiGraphics g, String text, int cx, int y, float scale, int argb) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1F);
        g.drawString(font, text, -font.width(text) / 2, 0, argb, false);
        g.pose().popPose();
    }

    private static int gradeColour(Grade grade) {
        return switch (grade) {
            case Z -> 0xFFB00020;
            case F -> RED;
            case D -> 0xFFFF8A3D;
            case C -> 0xFFFFD23D;
            case B -> 0xFFA6FF4D;
            case A -> 0xFF5CC8F0;
            case S -> 0xFFFFE066;
            case NUKE -> 0xFFF4C20D;
        };
    }
}
