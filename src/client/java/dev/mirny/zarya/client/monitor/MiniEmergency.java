package dev.mirny.zarya.client.monitor;

final class MiniEmergency {
    private static final int YELLOW = 0xFFFFCC00;
    private static final int BLACK = 0xFF0A0A0A;

    private static final int NARROW = 150;
    private static final int SHORT = 150;

    private static final float FRAME = 4;
    private static final float MAX_DIGITS = 10.5F;
    private static final double FLASH_BELOW = 10;

    private MiniEmergency() {
    }

    static void draw(Canvas c, int w, int h, float time, double countdown) {
        if (w < NARROW) tall(c, w, h, time, countdown);
        else if (h < SHORT) strip(c, w, h, time, countdown);
        else full(c, w, h, time, countdown);
    }

    private static void full(Canvas c, int w, int h, float time, double countdown) {
        float margin = 16;
        float stripe = 14;
        background(c, w, h, stripe);

        float headerY = stripe + 8;
        if (((int) (time * 2)) % 2 == 0) c.rect(margin, headerY + 1, 10, 10, BLACK);
        c.text("EMERGENCY MODE", margin + 18, headerY, 1.6F, BLACK);
        c.textRight("FACILITY STATUS: CRITICAL", w - margin, headerY + 3, 1F, BLACK);
        c.rect(margin, headerY + 18, w - 2 * margin, 2.5F, BLACK);
        c.textCentered("AUXILIARY SHIELDING FAILURE IN", w / 2F, headerY + 26, 1.3F, BLACK);

        clock(c, margin, headerY + 42, w - margin, h - stripe - 12, time, countdown);
    }

    private static void strip(Canvas c, int w, int h, float time, double countdown) {
        float margin = 12;
        float stripe = 8;
        background(c, w, h, stripe);

        float y = stripe + 5;
        if (((int) (time * 2)) % 2 == 0) c.rect(margin, y + 1, 8, 8, BLACK);
        c.text("EMERGENCY MODE", margin + 14, y, 1.3F, BLACK);
        String status = "FACILITY STATUS: CRITICAL";
        float used = margin + 14 + c.textWidth("EMERGENCY MODE", 1.3F) + 12;
        if (used + c.textWidth(status, 0.9F) <= w - margin) c.textRight(status, w - margin, y + 2, 0.9F, BLACK);
        c.rect(margin, y + 13, w - 2 * margin, 2, BLACK);
        c.textCentered("AUXILIARY SHIELDING FAILURE IN", w / 2F, y + 18, 1F, BLACK);

        clock(c, margin, y + 30, w - margin, h - stripe - 5, time, countdown);
    }

    private static void tall(Canvas c, int w, int h, float time, double countdown) {
        float margin = 8;
        float stripe = 14;
        background(c, w, h, stripe);

        float y = stripe + 6;
        if (((int) (time * 2)) % 2 == 0) c.rect(margin, y + 1, 7, 7, BLACK);
        c.text("EMERGENCY MODE", margin + 11, y, 1F, BLACK);
        c.rect(margin, y + 12, w - 2 * margin, 2, BLACK);
        c.textCentered("FACILITY STATUS:", w / 2F, y + 17, 0.9F, BLACK);
        c.textCentered("CRITICAL", w / 2F, y + 27, 0.9F, BLACK);
        c.textCentered("AUXILIARY", w / 2F, y + 42, 1F, BLACK);
        c.textCentered("SHIELDING", w / 2F, y + 52, 1F, BLACK);
        c.textCentered("FAILURE IN", w / 2F, y + 62, 1F, BLACK);

        boolean flash = countdown < FLASH_BELOW && ((int) (time * 4)) % 2 == 0;
        float x0 = margin;
        float x1 = w - margin;
        float y0 = y + 76;
        float y1 = h - stripe - 6;
        box(c, x0, y0, x1, y1, flash);
        String[] parts = MonitorEmergency.clock(countdown).split(":");
        String[] lines = {parts[0] + ":", parts[1] + ":", parts[2]};
        float gap = 4;
        float scale = Math.min(MAX_DIGITS, Math.min(MiniScreens.fit(c, "037", MAX_DIGITS, x1 - x0 - 2 * (FRAME + 4)),
                (y1 - y0 - 2 * FRAME - 2 * gap - 8) / 3 / 8));
        float lineHeight = 8 * scale;
        float top = y0 + (y1 - y0 - (3 * lineHeight + 2 * gap)) / 2;
        for (int i = 0; i < 3; i++) {
            c.textCentered(lines[i], w / 2F, top + i * (lineHeight + gap), scale, flash ? YELLOW : BLACK);
        }
    }

    private static void background(Canvas c, int w, int h, float stripe) {
        c.layer(0);
        c.rect(0, 0, w, h, YELLOW);
        c.layer(1);
        float s = 0.38F * stripe / 14;
        MonitorError.hazard(c, 0, 0, w, stripe, s, BLACK);
        MonitorError.hazard(c, 0, h - stripe, w, h, s, BLACK);
    }

    private static void clock(Canvas c, float x0, float y0, float x1, float y1, float time, double countdown) {
        boolean flash = countdown < FLASH_BELOW && ((int) (time * 4)) % 2 == 0;
        box(c, x0, y0, x1, y1, flash);
        String clock = MonitorEmergency.clock(countdown);
        float scale = Math.min(MiniScreens.fit(c, clock, MAX_DIGITS, x1 - x0 - 2 * (FRAME + 6)), (y1 - y0 - 2 * FRAME - 4) / 8);
        c.textCentered(clock, (x0 + x1) / 2, y0 + (y1 - y0 - 8 * scale) / 2, scale, flash ? YELLOW : BLACK);
    }

    private static void box(Canvas c, float x0, float y0, float x1, float y1, boolean filled) {
        if (filled) {
            c.rect(x0, y0, x1 - x0, y1 - y0, BLACK);
            return;
        }
        c.rect(x0, y0, x1 - x0, FRAME, BLACK);
        c.rect(x0, y1 - FRAME, x1 - x0, FRAME, BLACK);
        c.rect(x0, y0, FRAME, y1 - y0, BLACK);
        c.rect(x1 - FRAME, y0, FRAME, y1 - y0, BLACK);
    }
}
