package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Snapshot;

final class EvacuationScreen {
    private static final int RED_BG = 0xFF260404;

    private EvacuationScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s) {
        ScreenLogic.EvacStage stage = ScreenLogic.evacStage(s.evacAge(), s.evacDepartAt());
        if (stage == ScreenLogic.EvacStage.CLOSED) sign(c, size, w, h, s);
        else active(c, size, w, h, s, stage);
    }

    private static void sign(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s) {
        float top = DressingScreens.header(c, size, w, "EVACUATION ROUTE", "EVACUATION\nROUTE", GREEN, null, 0);
        float edge = DressingScreens.edge(size);
        switch (size) {
            case W3H2 -> {
                float mid = (top + h - DressingScreens.FOOTER_HEIGHT) / 2;
                float x = 118;
                DressingScreens.arrowRight(c, 62, mid, 84, GREEN);
                DressingScreens.fitted(c, "ASSEMBLY", x, mid - 49, 2.2F, w - x - edge, WHITE);
                DressingScreens.fitted(c, "POINT", x, mid - 23, 2.2F, w - x - edge, WHITE);
                DressingScreens.fitted(c, "PLATFORM B", x, mid + 23, 1.5F, w - x - edge, GREEN);
                DressingScreens.fitted(c, "LEVEL 1 - NORTH CORRIDOR", x, mid + 45, 1F, w - x - edge, GREY);
                DressingScreens.footer(c, w, h, "DATUM - EMERGENCY WAYFINDING / KEEP CLEAR", s);
            }
            case W3H1 -> {
                float x = 80;
                DressingScreens.arrowRight(c, 44, 70, 44, GREEN);
                DressingScreens.fitted(c, "ASSEMBLY POINT", x, 44, 1.6F, w - x - edge, WHITE);
                DressingScreens.fitted(c, "PLATFORM B", x, 64, 1.2F, w - x - edge, GREEN);
                DressingScreens.fitted(c, "LEVEL 1 - NORTH CORRIDOR", x, 82, 1F, w - x - edge, GREY);
            }
            case W2H1 -> {
                float x = 62;
                DressingScreens.arrowRight(c, 34, 66, 36, GREEN);
                DressingScreens.fitted(c, "ASSEMBLY POINT", x, 38, 1.2F, w - x - edge, WHITE);
                DressingScreens.fitted(c, "PLATFORM B", x, 58, 1F, w - x - edge, GREEN);
                DressingScreens.fitted(c, "LEVEL 1", x, 74, 1F, w - x - edge, GREY);
            }
            case W1H2 -> {
                DressingScreens.arrowUp(c, w / 2F, 82, 50, GREEN);
                DressingScreens.wrapped(c, "ASSEMBLY POINT", edge, 120, w - 2 * edge, 1.2F, 13, WHITE, 2);
                DressingScreens.fitted(c, "PLATFORM B", edge, 152, 1.2F, w - 2 * edge, GREEN);
                DressingScreens.fitted(c, "LEVEL 1", edge, 170, 1F, w - 2 * edge, GREY);
            }
        }
    }

    private static void active(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, ScreenLogic.EvacStage stage) {
        DressingScreens.takeover(c, w, h, RED_BG, RED);
        String head = ScreenLogic.evacHeadline(stage, s.evacTransfer());
        String detail = ScreenLogic.evacDetail(stage, s.evacTransfer());
        String word = s.evacTransfer() ? "CREW TRANSFER" : "EVACUATE";
        boolean counting = stage != ScreenLogic.EvacStage.DEPARTED && stage != ScreenLogic.EvacStage.ARRIVED;
        String count = DressingScreens.countdown(ScreenLogic.evacSecondsToNext(s.evacAge(), s.evacDepartAt()));
        float edge = DressingScreens.edge(size);

        switch (size) {
            case W3H2 -> {
                DressingScreens.centered(c, w, 14, word, s.evacTransfer() ? 2.4F : 3.4F, RED);
                DressingScreens.centered(c, w, 52, head, 1.8F, WHITE);
                DressingScreens.arrowRight(c, 66, 124, 64, RED);
                DressingScreens.wrapped(c, detail, 112, 108, w - 112 - edge, 1.3F, 15, WHITE, 3);
                if (counting) DressingScreens.centered(c, w, 186, count, 2.4F, RED);
                DressingScreens.footer(c, w, h, "DATUM - EMERGENCY WAYFINDING", s);
            }
            case W3H1 -> {
                float x = 66;
                DressingScreens.arrowRight(c, 34, 56, 44, RED);
                DressingScreens.fitted(c, word, x, 8, 2F, w - x - edge, RED);
                DressingScreens.fitted(c, head, x, 34, 1.2F, w - x - edge, WHITE);
                DressingScreens.fitted(c, detail, x, 52, 1F, w - x - edge, GREY);
                if (counting) DressingScreens.fitted(c, count, x, 76, 1.6F, w - x - edge, RED);
            }
            case W2H1 -> {
                float x = 54;
                DressingScreens.arrowRight(c, 28, 56, 34, RED);
                DressingScreens.fitted(c, word, x, 8, 1.6F, w - x - edge, RED);
                DressingScreens.fitted(c, head, x, 30, 1F, w - x - edge, WHITE);
                DressingScreens.wrapped(c, detail, x, 46, w - x - edge, 0.85F, 10, GREY, 2);
                if (counting) DressingScreens.fitted(c, count, x, 82, 1.4F, w - x - edge, RED);
            }
            case W1H2 -> {
                DressingScreens.wrapped(c, word, edge, 6, w - 2 * edge, s.evacTransfer() ? 1F : 1.5F, 10, RED, 2);
                DressingScreens.arrowUp(c, w / 2F, 56, 40, RED);
                DressingScreens.wrapped(c, head, edge, 88, w - 2 * edge, 1.2F, 13, WHITE, 3);
                DressingScreens.wrapped(c, detail, edge, 134, w - 2 * edge, 0.85F, 11, GREY, 4);
                if (counting) DressingScreens.centered(c, w, h - 28, count, 1.4F, RED);
            }
        }
    }
}
