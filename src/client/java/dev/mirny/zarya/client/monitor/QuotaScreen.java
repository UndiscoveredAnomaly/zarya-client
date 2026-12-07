package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;

public final class QuotaScreen {
    private static final int BG = 0xFF061410;
    private static final float LINE = 9F;
    private static final float TALL = 1.6F;

    private QuotaScreen() {
    }

    public static void draw(Canvas c, int w, int h, float time, int shift) {
        c.layer(0);
        c.rect(0, 0, w, h, BG);
        c.layer(1);
        boolean tall = w / (float) h < TALL;
        String[] title = tall ? new String[]{"SHIFT", "QUOTA", "MET"} : new String[]{"SHIFT QUOTA MET"};
        String[] sub = tall ? new String[]{"REACTOR", "SHUTDOWN", "AVAILABLE"} : new String[]{"REACTOR SHUTDOWN AVAILABLE"};
        float room = w * 0.88F;
        float titleScale = fit(c, title, room);
        float subScale = Math.min(fit(c, sub, room), titleScale * 0.55F);
        float label = Math.min(subScale, 1.2F);
        float total = title.length * LINE * titleScale * 1.15F + LINE * titleScale * 0.5F + sub.length * LINE * subScale * 1.15F + LINE * label * 2F;
        float limit = h * 0.84F;
        if (total > limit) {
            float k = limit / total;
            titleScale *= k;
            subScale *= k;
            label *= k;
            total = limit;
        }
        float y = (h - total) / 2F;
        c.rect(w * 0.06F, y - LINE * 0.6F * titleScale, w * 0.88F, Math.max(1F, h / 120F), GREEN);
        String tag = "SHIFT " + shift;
        c.textCentered(tag, w / 2F, y, label, GREY);
        y += LINE * label * 2F;
        for (String line : title) {
            c.textCentered(line, w / 2F, y, titleScale, GREEN);
            y += LINE * titleScale * 1.15F;
        }
        y += LINE * titleScale * 0.5F;
        boolean on = (int) (time * 1.2F) % 2 == 0;
        int colour = on ? AMBER : 0xFF7A5424;
        for (String line : sub) {
            c.textCentered(line, w / 2F, y, subScale, colour);
            y += LINE * subScale * 1.15F;
        }
        c.rect(w * 0.06F, y + LINE * 0.4F * subScale, w * 0.88F, Math.max(1F, h / 120F), GREEN);
    }

    private static float fit(Canvas c, String[] lines, float room) {
        float scale = 6F;
        for (String line : lines) scale = Math.min(scale, room / c.textWidth(line, 1F));
        return Math.max(0.3F, scale);
    }
}
