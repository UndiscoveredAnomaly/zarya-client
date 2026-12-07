package dev.mirny.zarya.client;

import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ShiftHud {
    private static final int MARGIN = 4;
    private static final int COLOUR = 0xFFE8E8E8;

    private static volatile int number;
    private static volatile double remaining;
    private static volatile boolean running;
    private static volatile boolean quotaMet;
    private static volatile long receivedNanos;

    private ShiftHud() {
    }

    public static void set(int shift, double secondsLeft, boolean clockRunning, boolean met) {
        number = shift;
        quotaMet = met;
        remaining = secondsLeft;
        running = clockRunning;
        receivedNanos = System.nanoTime();
    }

    public static void reset() {
        number = 0;
        quotaMet = false;
    }

    public static boolean quotaMet() {
        return quotaMet;
    }

    public static int number() {
        return number;
    }

    public static double left() {
        double left = remaining;
        if (running) left -= (System.nanoTime() - receivedNanos) / 1e9;
        return Math.max(0, left);
    }

    public static String clock(double seconds) {
        long total = (long) Math.ceil(seconds);
        return String.format(Locale.ROOT, "%d:%02d:%02d", total / 3600, total / 60 % 60, total % 60);
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        if (number <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        String text = quotaMet ? "SHIFT " + number + "  QUOTA MET" : "SHIFT " + number + "  " + clock(left());
        graphics.drawString(mc.font, text, MARGIN, MARGIN, COLOUR, true);
    }
}
