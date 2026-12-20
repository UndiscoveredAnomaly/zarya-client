package dev.mirny.zarya.client.comms;

import static dev.mirny.zarya.client.comms.CommsPages.DIM;
import static dev.mirny.zarya.client.comms.CommsPages.DIM2;
import static dev.mirny.zarya.client.comms.CommsPages.FBG;
import static dev.mirny.zarya.client.comms.CommsPages.GOOD;
import static dev.mirny.zarya.client.comms.CommsPages.HDR;
import static dev.mirny.zarya.client.comms.CommsPages.HOVER;
import static dev.mirny.zarya.client.comms.CommsPages.LINE;
import static dev.mirny.zarya.client.comms.CommsPages.PAN;
import static dev.mirny.zarya.client.comms.CommsPages.TX;

import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.common.RequisitionItem;
import dev.mirny.zarya.common.RequisitionView;
import java.util.Locale;

final class RequisitionPages {
    private static final int FV = 0xFFFFD27A;
    private static final int WARN = 0xFFFFB000;
    private static final String[] LIFT = {"AWAY", "ARRIVING", "DOCKED", "SENDING"};
    private static final String[] DOORS = {"CLOSED", "CLOSED", "OPEN", "CLOSED"};
    private static final float PY = 22;
    private static final float PH = 78;
    private static final float[] PX = {6, 80, 154};
    private static final float PW = 64;

    private RequisitionPages() {
    }

    private static String money(long value) {
        return "$ " + String.format(Locale.ROOT, "%,d", value);
    }

    private static float fit(Canvas c, String s, float scale, float w) {
        while (c.textWidth(s, scale) > w && scale > 0.3F) scale -= 0.05F;
        return scale;
    }

    private static void panel(Canvas c, float x, float w, String title, String right) {
        c.rect(x, PY, w, PH, PAN);
        CommsPages.outline(c, x, PY, w, PH, DIM);
        c.rect(x + 1, PY + 1, w - 2, 8, HDR);
        CommsPages.text(c, title, x + 3, PY + 2.3F, 0.5F, LINE);
        if (right != null) c.text(right, x + w - 3 - c.textWidth(right, 0.5F), PY + 2.3F, 0.5F, DIM2);
    }

    private static final int ROW = 9;
    private static final int CAT_ROWS = 6;
    private static final int ORDER_ROWS = 5;

    private static void row(Canvas c, CommsUi ui, String id, float x, float y, float w, String left, String right) {
        boolean over = ui != null && ui.hover(x, y, w, ROW);
        if (over) c.rect(x, y, w, ROW, HOVER);
        float rw = c.textWidth(right, 0.5F);
        float scale = fit(c, left, 0.5F, w - rw - 7);
        c.text(left, x + 3, y + 2.2F, scale, TX);
        c.text(right, x + w - 3 - rw, y + 2.2F, 0.5F, FV);
        if (ui != null && id != null) ui.add(id, x, y, w, ROW);
    }

    private static int clampScroll(int scroll, int total, int visible) {
        return Math.max(0, Math.min(scroll, Math.max(0, total - visible)));
    }

    private static void arrows(Canvas c, CommsUi ui, String up, String down, float x, boolean canUp, boolean canDown) {
        CommsPages.button(c, ui, up, x - 20, PY + 1.5F, 8, 6, "^", 0.45F, DIM, TX, 0, canUp, null);
        CommsPages.button(c, ui, down, x - 11, PY + 1.5F, 8, 6, "V", 0.45F, DIM, TX, 0, canDown, null);
    }

    static void online(Canvas c, CommsUi ui, CommsPages.Model m) {
        RequisitionView v = RequisitionState.view();
        CommsPages.deptHeader(c, m);
        boolean away = v.lift() == 0;

        RequisitionItem[] all = RequisitionItem.values();
        m.reqScrollCat = clampScroll(m.reqScrollCat, all.length, CAT_ROWS);
        panel(c, PX[0], PW + 6, "CATALOGUE", null);
        arrows(c, ui, "rq:cu", "rq:cd", PX[0] + PW + 6, m.reqScrollCat > 0, m.reqScrollCat < all.length - CAT_ROWS);
        c.text("BUDGET " + money(v.budget()), PX[0] + 3, PY + 11.5F, 0.5F, DIM2);
        for (int r = 0; r < CAT_ROWS && m.reqScrollCat + r < all.length; r++) {
            int i = m.reqScrollCat + r;
            row(c, ui, "rq:add:" + i, PX[0] + 2, PY + 19 + r * ROW, PW + 2, all[i].consoleLabel(), money(all[i].price));
        }

        int lines = v.lineItems().length;
        m.reqScrollOrd = clampScroll(m.reqScrollOrd, lines, ORDER_ROWS);
        panel(c, PX[1], PW + 6, "ORDER", lines + (lines == 1 ? " LINE" : " LINES"));
        if (lines > ORDER_ROWS) {
            c.rect(PX[1] + PW + 6 - 52, PY + 1, 28, 8, HDR);
            arrows(c, ui, "rq:ou", "rq:od", PX[1] + PW + 6 - 22, m.reqScrollOrd > 0, m.reqScrollOrd < lines - ORDER_ROWS);
        }
        for (int r = 0; r < ORDER_ROWS && m.reqScrollOrd + r < lines; r++) {
            int i = m.reqScrollOrd + r;
            RequisitionItem item = RequisitionItem.at(v.lineItems()[i]);
            row(c, ui, "rq:rm:" + i, PX[1] + 2, PY + 11 + r * ROW, PW + 2, item == null ? "?" : item.consoleLabel(), v.lineCounts()[i] + " PK");
        }
        if (lines == 0) c.text("NO LINES", PX[1] + 4, PY + 13, 0.5F, DIM);
        else c.text("CLICK A LINE TO REMOVE", PX[1] + 4, PY + 70, 0.4F, DIM);
        c.rect(PX[1] + 2, PY + 57, PW + 2, 11, FBG);
        CommsPages.outline(c, PX[1] + 2, PY + 57, PW + 2, 11, DIM);
        c.text("TOTAL", PX[1] + 5, PY + 60.5F, 0.5F, DIM2);
        String total = money(v.total());
        c.text(total, PX[1] + PW + 1 - c.textWidth(total, 0.6F), PY + 60.5F, 0.6F, FV);

        panel(c, PX[2], PW, "CARGO LIFT", null);
        int state = Math.max(0, Math.min(LIFT.length - 1, v.lift()));
        int stateColour = state == 2 ? GOOD : state == 0 ? DIM2 : WARN;
        c.rect(PX[2] + 2, PY + 11, PW - 4, 13, FBG);
        CommsPages.outline(c, PX[2] + 2, PY + 11, PW - 4, 13, DIM);
        c.text(LIFT[state], PX[2] + PW - 5 - c.textWidth(LIFT[state], 0.8F), PY + 15, 0.8F, stateColour);
        String eta = state == 1 || state == 3 ? CommsPages.clock(v.seconds() * 20) : "--:--";
        c.text(state == 3 ? "RETURN" : "ARRIVAL", PX[2] + 4, PY + 28, 0.5F, DIM2);
        c.text(eta, PX[2] + PW - 4 - c.textWidth(eta, 0.55F), PY + 28, 0.55F, FV);
        c.text("DOORS", PX[2] + 4, PY + 37, 0.5F, DIM2);
        String doors = DOORS[state];
        c.text(doors, PX[2] + PW - 4 - c.textWidth(doors, 0.55F), PY + 37, 0.55F, FV);
        if (!v.message().isEmpty()) c.text(v.message().toUpperCase(Locale.ROOT), PX[2] + 4, PY + 46, fit(c, v.message(), 0.45F, PW - 8), WARN);
        CommsPages.button(c, ui, "rq:call", PX[2] + 2, PY + 55, PW - 4, 10, "CALL LIFT", 0.6F, LINE, TX, 0, v.canCall(), away ? "ORDER EMPTY" : "LIFT IN USE");
        CommsPages.button(c, ui, "rq:send", PX[2] + 2, PY + 66, PW - 4, 10, "SEND LIFT", 0.6F, LINE, TX, 0, v.canSend(), null);
    }
}
