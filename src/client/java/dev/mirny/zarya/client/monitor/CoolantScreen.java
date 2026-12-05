package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.TRACK;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;
import static dev.mirny.zarya.client.monitor.MonitorScreens.fmt;

import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;

public final class CoolantScreen {
    private static final float MARGIN = 12;

    private CoolantScreen() {
    }

    public static void draw(Canvas c, int w, int h, Snapshot s, float time) {
        double level = Math.max(0, Math.min(1, s.reservoir() / 100));
        float top = MARGIN;
        c.text("COOLANT RESERVOIR", MARGIN, top, 1.8F, CYAN);
        c.textRight("CC-04", w - MARGIN, top + 2, 1.2F, DIM);
        c.rect(MARGIN, top + 20, w - 2 * MARGIN, 1, DIM);

        int levelColour = level < ReactorConstants.RESERVOIR_LOW / 100 ? RED : level < 0.5 ? AMBER : CYAN;
        c.text("RESERVOIR LEVEL", MARGIN, top + 27, 1.1F, GREY);
        c.textRight(String.format("%.0f %%", level * 100), w - MARGIN, top + 24, 2.2F, levelColour);

        float barX = MARGIN;
        float barY = top + 47;
        float barW = w - 2 * MARGIN;
        float barH = 20;
        c.rect(barX, barY, barW, barH, TRACK);
        c.rect(barX, barY, (float) (barW * level), barH, levelColour);
        for (int i = 1; i < 4; i++) {
            float x = barX + barW * i / 4F;
            c.rect(x - 0.5F, barY - 2, 1, barH + 4, DIM);
        }
        c.text("0", barX, barY + barH + 3, 0.8F, DIM);
        c.textRight("100", barX + barW, barY + barH + 3, 0.8F, DIM);

        float column = (w - 3 * MARGIN) / 2;
        float feedX = MARGIN;
        float mainX = MARGIN * 2 + column;
        float rowY = barY + barH + 20;

        c.text("FEED PUMPS", feedX, rowY, 1.15F, CYAN);
        c.text("MAIN PUMPS", mainX, rowY, 1.15F, CYAN);
        c.rect(feedX, rowY + 16, column, 1, DIM);
        c.rect(mainX, rowY + 16, column, 1, DIM);

        for (int i = 0; i < ReactorConstants.RESERVOIR_PUMPS; i++) {
            float y = rowY + 25 + i * 25;
            boolean on = s.reservoirPumpOn(i);
            double speed = s.reservoirPumpSpeed(i);
            boolean powered = s.powerOn();
            String state;
            int colour;
            double flow;
            if (!powered) {
                state = "NO PWR";
                colour = AMBER;
                flow = 0;
            } else if (on && speed >= 1) {
                state = "RUN";
                colour = GREEN;
                flow = 1;
            } else if (on) {
                state = "STARTING";
                colour = YELLOW;
                flow = speed;
            } else if (speed > 0) {
                state = "STOPPING";
                colour = YELLOW;
                flow = speed;
            } else {
                state = "STOP";
                colour = RED;
                flow = 0;
            }
            row(c, feedX, y, column, "P-20" + (i + 1), state, colour, flow);
        }

        for (int i = 0; i < ReactorConstants.PUMPS; i++) {
            float y = rowY + 25 + i * 25;
            boolean broken = s.pumpBroken(i);
            boolean on = s.pumpOn(i);
            String state = broken ? "FAULT" : on ? "RUN" : "OFF";
            int colour = broken ? RED : on ? GREEN : AMBER;
            row(c, mainX, y, column, "P-10" + (i + 1), state, colour, s.pumpLevel()[i] / 100);
        }

        c.rect(0, h - 18, w, 18, FOOTER);
        c.text("COOLANT CONTROL / RESERVOIR FEED", MARGIN, h - 13, 0.9F, FOOTER_TEXT);
        c.textRight("LOOP " + fmt("%.0f%%", s.coolant()), w - MARGIN, h - 13, 0.9F,
                s.coolant() < 25 ? AMBER : FOOTER_TEXT);
    }

    private static void row(Canvas c, float x, float y, float width, String name, String state, int colour,
                            double flow) {
        c.text(name, x, y, 1.0F, GREY);
        c.rect(x + 40, y + 1, 5, 5, colour);
        c.text(state, x + 51, y, 0.95F, colour);
        float barX = x + width - 54;
        c.rect(barX, y + 2, 52, 5, TRACK);
        c.rect(barX, y + 2, (float) (52 * Math.max(0, Math.min(1, flow))), 5, colour);
    }
}
