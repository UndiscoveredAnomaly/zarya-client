package dev.mirny.zarya.client;

import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ShiftHud {
    private static final int MARGIN = 4;
    private static final int COLOUR = 0xFFE8E8E8;

    private static volatile int number;
    private static volatile double age;
    private static volatile boolean running;
    private static volatile boolean quotaMet;
    private static volatile long receivedNanos;

    private ShiftHud() {
    }

    public static void set(int shift, double shiftAge, boolean clockRunning, boolean met) {
        number = shift;
        quotaMet = met;
        age = shiftAge;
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

    public static double elapsed() {
        double now = age;
        if (running) now += (System.nanoTime() - receivedNanos) / 1e9;
        return Math.max(0, now);
    }

    public static String clock(double seconds) {
        long total = (long) Math.floor(seconds);
        return String.format(Locale.ROOT, "%d:%02d:%02d", total / 3600, total / 60 % 60, total % 60);
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        if (number <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || RecordMode.on() || mc.getDebugOverlay().showDebugScreen()) return;
        String text = quotaMet ? "SHIFT " + number + "  QUOTA MET" : "SHIFT " + number + "  " + clock(elapsed());
        graphics.drawString(mc.font, text, MARGIN, MARGIN, COLOUR, true);
    }
}
