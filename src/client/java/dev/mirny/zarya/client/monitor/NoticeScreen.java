package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Snapshot;
import java.util.List;

final class NoticeScreen {
    private record Notice(String title, String body) {
    }

    private static final List<Notice> NOTICES = List.of(
            new Notice("COOLANT SAMPLING",
                    "Samples are due from loops A and B before 18:00. Collect them at the thermal lab, not on the reactor deck."),
            new Notice("SAFETY BRIEFING",
                    "Mandatory briefing for all new arrivals at 09:00 in the briefing room. Bring your dosimeter and your permit."),
            new Notice("LOST DOSIMETER",
                    "A personal dosimeter was handed in at the gatehouse. The owner should collect it in person. Do not share readings."),
            new Notice("CANTEEN HOURS",
                    "Hot food is served 06:00-09:00, 12:00-14:00 and 18:00-21:00. Night ration cards are issued at the gatehouse."),
            new Notice("SPILLS AND BREAKAGES",
                    "Report any spill to the shift supervisor. Do not clean unknown coolant without gloves, a mask and the right kit."),
            new Notice("VISITOR INDUCTION",
                    "Visitors must be escorted at all times. Reactor chamber access needs a written permit from the shift engineer."));

    private NoticeScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time) {
        int index = ScreenLogic.noticeIndex(time, NOTICES.size());
        Notice notice = NOTICES.get(index);
        String count = (index + 1) + "/" + NOTICES.size();
        float top = DressingScreens.header(c, size, w, "NOTICE BOARD", "NOTICE\nBOARD", CYAN, count, GREY);
        float edge = DressingScreens.edge(size);
        float room = w - 2 * edge;

        switch (size) {
            case W3H2 -> {
                DressingScreens.fitted(c, notice.title(), edge, top + 4, 2F, room, AMBER);
                DressingScreens.wrapped(c, notice.body(), edge, top + 32, room, 1.4F, 18, WHITE, 6);
                dots(c, w, h - 30, index);
                DressingScreens.footer(c, w, h, "DATUM - POSTED BY ADMINISTRATION", s);
            }
            case W3H1 -> {
                DressingScreens.fitted(c, notice.title(), edge, top + 5, 1.2F, room, AMBER);
                DressingScreens.wrapped(c, notice.body(), edge, top + 22, room, 1F, 12, WHITE, 5);
            }
            case W2H1 -> {
                DressingScreens.fitted(c, notice.title(), edge, top + 4, 1F, room, AMBER);
                DressingScreens.wrapped(c, notice.body(), edge, top + 20, room, 0.9F, 11, WHITE, 7);
            }
            case W1H2 -> {
                DressingScreens.wrapped(c, notice.title(), edge, top + 4, room, 1.2F, 12, AMBER, 3);
                DressingScreens.wrapped(c, notice.body(), edge, top + 48, room, 0.85F, 11, WHITE, 11);
                dots(c, w, h - 12, index);
            }
        }
    }

    private static void dots(Canvas c, int w, float y, int index) {
        c.layer(1);
        float step = 9;
        float x = w / 2F - (NOTICES.size() * step) / 2F;
        for (int i = 0; i < NOTICES.size(); i++) {
            c.rect(x + i * step, y, 4, 4, i == index ? AMBER : DIM);
        }
    }
}
