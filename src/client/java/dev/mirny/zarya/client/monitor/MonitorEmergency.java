package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class MonitorEmergency {
    private static final int YELLOW = 0xFFFFCC00;
    private static final int BLACK = 0xFF0A0A0A;

    private static final float MARGIN = 28;
    private static final float STRIPE = 14;
    private static final float BOX_TOP = 82;
    private static final float BOX_HEIGHT = 150;
    private static final float FRAME = 5;
    private static final float MAX_DIGITS = 10.5F;
    private static final double FLASH_BELOW = 10;

    private static final String ERR = "ERR";

    private static final String[] OFFLINE = {
            "REACTOR CONTROL LINK", "CBL TELEMETRY", "COOLING TELEMETRY", "MRSA CHANNELS", "ATMOSPHERIC PURGE"};

    private MonitorEmergency() {
    }

    static void draw(Canvas c, Snapshot s, float time, double countdown) {
        int w = MonitorScreens.W;
        int h = MonitorScreens.H;
        c.layer(0);
        c.rect(0, 0, w, h, YELLOW);

        c.layer(1);
        MonitorError.hazard(c, 0, 0, w, STRIPE, 0.38F, BLACK);
        MonitorError.hazard(c, 0, h - STRIPE, w, h, 0.38F, BLACK);

        float headerY = STRIPE + 12;
        if (((int) (time * 2)) % 2 == 0) c.rect(MARGIN, headerY + 1, 14, 14, BLACK);
        c.text("EMERGENCY MODE", MARGIN + 24, headerY, 2.2F, BLACK);
        c.textRight("FACILITY STATUS: CRITICAL", w - MARGIN, headerY + 5, 1.5F, BLACK);
        c.rect(MARGIN, headerY + 25, w - 2 * MARGIN, 3, BLACK);

        c.textCentered("AUXILIARY SHIELDING FAILURE IN", w / 2F, headerY + 38, 1.9F, BLACK);

        boolean flash = countdown < FLASH_BELOW && ((int) (time * 4)) % 2 == 0;
        float x0 = MARGIN;
        float x1 = w - MARGIN;
        float y0 = BOX_TOP;
        float y1 = BOX_TOP + BOX_HEIGHT;
        if (flash) c.rect(x0, y0, x1 - x0, y1 - y0, BLACK);
        else frame(c, x0, y0, x1, y1);
        String clock = clock(countdown);
        float scale = fit(c, clock, MAX_DIGITS, x1 - x0 - 2 * (FRAME + 14));
        float textHeight = 8 * scale;
        c.textCentered(clock, w / 2F, y0 + (BOX_HEIGHT - textHeight) / 2, scale, flash ? YELLOW : BLACK);

        float barY = y1 + 10;
        float fraction = (float) Math.max(0, Math.min(1, countdown / ReactorConstants.P3_LENGTH));
        frame(c, x0, barY, x1, barY + 12, 2);
        c.rect(x0 + 4, barY + 4, (x1 - x0 - 8) * fraction, 4, BLACK);

        float rowsY = barY + 28;
        float row = 14;
        float colRight = w / 2F + 14;
        boolean linked = s.rcmsLinked();
        String tempPrefix = "CORE TEMPERATURE - ";
        float tempW = colRight - x0 - c.textWidth(tempPrefix, 1.35F) - 8;
        ReactorTemps.Text tempText = ReactorTemps.format(s.temp(),
                (v, u) -> c.textWidth(v + " " + u, 1.35F) <= tempW);
        c.text(tempPrefix + (linked ? tempText.label() : ERR), x0, rowsY, 1.35F, BLACK);
        c.text("CHAMBER PRESSURE - " + (linked ? String.format(Locale.ROOT, "%,.0f KPA", s.pressure()) : ERR),
                x0, rowsY + row, 1.35F, BLACK);
        c.text("MRSA INTEGRITY - " + (!linked ? ERR : s.auxiliaryShielding() ? "AUXILIARY" : String.format(Locale.ROOT, "%.0f %%", s.integrity())),
                x0, rowsY + 2 * row, 1.35F, BLACK);
        c.text("FACILITY POWER - " + (!linked ? ERR : s.powerSource()),
                x0, rowsY + 3 * row, 1.35F, BLACK);

        c.text("SYSTEMS OFFLINE", colRight, rowsY, 1.35F, BLACK);
        c.rect(colRight, rowsY + 10, c.textWidth("SYSTEMS OFFLINE", 1.35F), 2, BLACK);
        for (int i = 0; i < OFFLINE.length && i < 4; i++) {
            c.text(OFFLINE[i], colRight, rowsY + row * (i + 1), 1.35F, BLACK);
        }
    }

    static String clock(double seconds) {
        long ms = Math.max(0, Math.round(seconds * 1000));
        return String.format(Locale.ROOT, "%02d:%02d:%03d", ms / 60000, ms / 1000 % 60, ms % 1000);
    }

    private static float fit(Canvas c, String text, float wanted, float maxWidth) {
        float width = c.textWidth(text, wanted);
        return width <= maxWidth ? wanted : wanted * maxWidth / width;
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1) {
        frame(c, x0, y0, x1, y1, FRAME);
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1, float t) {
        c.rect(x0, y0, x1 - x0, t, BLACK);
        c.rect(x0, y1 - t, x1 - x0, t, BLACK);
        c.rect(x0, y0, t, y1 - y0, BLACK);
        c.rect(x1 - t, y0, t, y1 - y0, BLACK);
    }
}
