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
    record Notice(String title, String body) {
    }

    static final List<Notice> NOTICES = List.of(
            new Notice("GREEN LINE", "Tram 14 withdrawn for maintenance."),
            new Notice("BLUE LINE", "Administration platform closed Saturday for track work."),
            new Notice("ORANGE LINE", "Cargo Yard platform 3 closed until Monday."),
            new Notice("RED LINE", "No service after 22:00 tonight."),
            new Notice("CANTEEN", "Closed Sunday."),
            new Notice("HOT WATER", "Off in Residential Wednesday, 02:00 to 06:00."),
            new Notice("POWER", "Residential power off Sunday, 03:00 to 04:00."),
            new Notice("LOST PROPERTY", "Keys found on Residential platform 2. Held at the gatehouse."),
            new Notice("MEDICAL", "Flu injections Tuesday, 10:00 to 12:00."),
            new Notice("MAIL", "Thursday's cargo run parcels at the gatehouse from Friday."),
            new Notice("LAUNDRY", "Collection moves to Mondays."),
            new Notice("FILM NIGHT", "Friday, 20:00, assembly hall."));

    private NoticeScreen() {
    }

    static void draw(Canvas raw, MiniMonitorSize size, int fw, int fh, Snapshot s, float time) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        int index = ScreenLogic.noticeIndex(time, NOTICES.size());
        Notice notice = NOTICES.get(index);
        boolean footer = h >= 500;
        boolean tight = w < 500;
        float y = Op.chrome(c, w, h, "NOTICE BOARD", s.alertCode(), null, 0, "DATUM - POSTED BY ADMINISTRATION", footer);
        float y1 = Op.bottom(h, footer);
        boolean large = !tight && h >= 600;
        float hh = large ? 82 : 56;
        Op.box(c, 14, y, w - 28, y1 - y, Op.PAN, Op.DIM, 1.5F);
        Op.box(c, 14, y, w - 28, hh, Op.HDR, Op.DIM, 1.5F);
        String count = "NOTICE " + (index + 1) + " / " + NOTICES.size();
        float cpx = large ? 32 : 22;
        float cw = tight ? 0 : Op.t(c, count, 32, y + hh / 2 + cpx * 0.35F, cpx, Op.DIM2);
        float tpx = Op.fit(c, notice.title(), large ? 56 : tight ? 30 : 36, w - 64 - cw - 30);
        if (tight) Op.t(c, notice.title(), 28, y + hh / 2 + tpx * 0.35F, tpx, Op.WARN);
        else Op.tr(c, notice.title(), w - 34, y + hh / 2 + tpx * 0.35F, tpx, Op.WARN);
        float dots = footer ? 48 : 0;
        float top = y + hh + 16;
        float avail = y1 - top - dots - 10;
        float room = w - 28 - 48;
        String body = notice.body();
        float px = 78;
        List<String> lines = List.of(body);
        for (float f = 78; f >= 14; f -= 2) {
            px = f;
            lines = MonitorBsod.wrap(c, body, room, Op.sc(f));
            float widest = 0;
            for (String line : lines) widest = Math.max(widest, Op.width(c, line, f));
            if (lines.size() * f * 1.32F <= avail && widest <= room) break;
        }
        float block = lines.size() * px * 1.32F;
        float base = top + Math.max(0, (avail - block) / 2) + px;
        for (int i = 0; i < lines.size(); i++) Op.t(c, lines.get(i), 38, base + i * px * 1.32F, px, Op.TX);
        if (footer) {
            float sp = Math.min(40, (w - 100) / NOTICES.size());
            for (int i = 0; i < NOTICES.size(); i++) {
                boolean on = i == index;
                Op.box(c, 36 + i * sp, y1 - 36, sp - 8, 12, on ? Op.WARN : Op.PAN2, on ? Op.WARN : Op.DIM, 1.5F);
            }
        }
    }
}
