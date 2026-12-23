package dev.mirny.zarya.client.tablet;

import static dev.mirny.zarya.client.tablet.TabletPaint.*;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.client.monitor.MonitorScreens;
import dev.mirny.zarya.comms.BannerTiming;
import dev.mirny.zarya.comms.CommsSection;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.EvacScript;
import dev.mirny.zarya.common.EvacTiming;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.item.TabletItem;
import dev.mirny.zarya.net.TabletActionPayload;
import dev.mirny.zarya.tablet.TabletKind;
import dev.mirny.zarya.tablet.TabletView;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class TabletScreen extends Screen {
    private static final int VW = 1070;
    private static final int VH = 790;
    private static final float UNITS_W = 13.4f;
    private static final float UNITS_H = 10.6f;
    private static final float GLASS_X0 = 2.65f;
    private static final float GLASS_X1 = 13.35f;
    private static final float GLASS_Y0 = 4.05f;
    private static final float GLASS_Y1 = 11.95f;
    private static final float GLASS_Z = 8.95f;
    private static final long RAISE_NANOS = 380_000_000L;
    private static final int READ_TICKS = 16;
    private static final int ACCEPT_TICKS = 24;
    private static final int REFRESH_TICKS = 10;
    private static final int ROWS = 14;
    private static final String[] SCHEDULE = {"02:00:00", "03:00:00", "03:30:00", "04:00:00"};

    private enum Phase4 { OFF, READING, RESULT }

    private final TabletKind kind;
    private final InteractionHand hand;
    private TabletView view = TabletView.EMPTY;
    private Phase4 phase = Phase4.OFF;
    private int phaseTick;
    private int tick;
    private int tab;
    private int crewMode;
    private int crewPage;
    private int laserSel = -1;
    private boolean typing;
    private String text = "";
    private long lastNanos = System.nanoTime();
    private float anim;
    private boolean closing;
    private int viewTick;
    private TabletPaint paint;

    public TabletScreen(TabletKind kind, InteractionHand hand) {
        super(Component.empty());
        this.kind = kind;
        this.hand = hand;
    }

    public TabletKind kind() {
        return kind;
    }

    public static float raised() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen instanceof TabletScreen s ? s.anim : 0;
    }

    public void receive(TabletKind from, TabletView next) {
        if (from != kind) return;
        view = next;
        viewTick = tick;
        if (next.result() == TabletView.Result.ACCEPTED) {
            if (phase == Phase4.READING || phase == Phase4.RESULT) {
                if (phase == Phase4.READING) {
                    phase = Phase4.RESULT;
                    phaseTick = Math.max(tick, phaseTick + READ_TICKS);
                }
            }
        } else {
            phase = Phase4.RESULT;
            phaseTick = Math.max(tick, phaseTick + READ_TICKS);
        }
    }

    private boolean live() {
        return phase == Phase4.RESULT && view.result() == TabletView.Result.ACCEPTED && tick - phaseTick >= ACCEPT_TICKS;
    }

    private void send(TabletActionPayload.Action action, String payload) {
        PacketDistributor.sendToServer(new TabletActionPayload(kind, action, payload));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    private void lower() {
        closing = true;
        typing = false;
    }

    @Override
    public void tick() {
        tick++;
        Minecraft mc = Minecraft.getInstance();
        ItemStack held = mc.player == null ? ItemStack.EMPTY : mc.player.getItemInHand(hand);
        if (!(held.getItem() instanceof TabletItem item) || item.kind() != kind) lower();
        if (live() && tick - viewTick >= REFRESH_TICKS) {
            viewTick = tick;
            send(TabletActionPayload.Action.REFRESH, "");
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / (float) RAISE_NANOS;
        lastNanos = now;
        anim = Math.max(0, Math.min(1, anim + (closing ? -dt : dt)));
        Minecraft mc = Minecraft.getInstance();
        if (closing && anim <= 0) {
            mc.setScreen(null);
            return;
        }
        ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getItemInHand(hand);
        if (stack.isEmpty()) return;
        float e = anim * anim * (3 - 2 * anim);
        float fit = Math.min(height * 0.97f / UNITS_H, width * 0.97f / UNITS_W);
        float s = fit * (0.3f + 0.7f * e);
        float cx = lerp(width * 0.84f, width / 2f, e);
        float cy = lerp(height * 1.02f, height / 2f, e);
        float rest = 1 - e;
        var q = new org.joml.Quaternionf().rotateY(-0.55f * rest).rotateX(0.35f * rest).rotateZ(0.25f * rest);

        var model = mc.getItemRenderer().getModel(stack, mc.level, mc.player, 0);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 200);
        g.pose().mulPose(q);
        g.pose().scale(16 * s, -16 * s, 16 * s);
        com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
        mc.getItemRenderer().render(stack, net.minecraft.world.item.ItemDisplayContext.NONE, false, g.pose(), g.bufferSource(),
                net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, model);
        g.flush();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        g.pose().popPose();

        float gx = cx + (GLASS_X0 - 8) * s;
        float gy = cy - (GLASS_Y1 - 8) * s;
        float k = (GLASS_X1 - GLASS_X0) * s / VW;
        paint = new TabletPaint(g);
        paint.mx = (int) ((mouseX - gx) / k);
        paint.my = (int) ((mouseY - gy) / k);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 200);
        g.pose().mulPose(q);
        g.pose().scale(s, -s, s);
        g.pose().translate(GLASS_X0 - 8, GLASS_Y1 - 8, GLASS_Z - 8);
        g.pose().scale((GLASS_X1 - GLASS_X0) / VW, -(GLASS_Y1 - GLASS_Y0) / VH, 1);
        paint.rect(0, 0, VW, VH, BG);
        page(paint);
        g.pose().popPose();
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private void page(TabletPaint p) {
        if (!live()) {
            login(p);
            return;
        }
        header(p, kind.title());
        int bodyTop = 58;
        if (kind == TabletKind.DIRECTOR) {
            switch (tab) {
                case 0 -> announce(p, bodyTop);
                case 1 -> evacuation(p, bodyTop);
                case 2 -> crew(p, bodyTop);
                default -> alerts(p, bodyTop);
            }
        } else {
            Snapshot s = ClientState.get();
            switch (tab) {
                case 0 -> reactor(p, s, bodyTop);
                case 1 -> lasers(p, s, bodyTop);
                case 2 -> cooling(p, s, bodyTop);
                default -> power(p, s, bodyTop);
            }
        }
        tabs(p);
    }

    private void header(TabletPaint p, String title) {
        p.rect(0, 0, VW, 46, HDR);
        p.rect(0, 45, VW, 2, LINE);
        p.rect(0, 0, 10, 46, kind.accent());
        p.text(title, 26, 12, 24, TX);
        AlertCode code = AlertCode.values()[Math.min(ClientState.get().alert(), AlertCode.values().length - 1)];
        String word = "CODE " + code.word().toUpperCase(Locale.ROOT);
        int w = p.width(word, 15) + 24;
        p.rect(VW - w - 14, 9, w, 28, 0xFF000000 | code.rgb());
        p.centre(word, VW - w / 2 - 14, 16, 15, code.rgb() == 0x0A0A0A || code == AlertCode.EPSILON ? AL : 0xFF111111);
    }

    private void tabs(TabletPaint p) {
        p.rect(0, 732, VW, 58, HDR);
        p.rect(0, 732, VW, 2, LINE);
        String[] names = kind.tabs();
        for (int i = 0; i < names.length; i++) p.button("tab:" + i, names[i], 12 + i * 160, 742, 150, 40, i == tab ? 1 : 0, 16);
        String tag = kind == TabletKind.DIRECTOR && tab == 0 ? (cooldown() > 0 ? "SEND LIMIT" : "SEND LIMIT READY") : "VIEW ONLY";
        int w = p.width(tag, 13) + 28;
        p.outline(VW - w - 12, 746, w, 32, 2, DIM);
        p.centre(tag, VW - w / 2 - 12, 755, 13, DIM2);
    }

    private void login(TabletPaint p) {
        p.rect(0, 0, VW, 46, HDR);
        p.rect(0, 45, VW, 2, LINE);
        p.rect(0, 0, 10, 46, kind.accent());
        p.text(kind.title(), 26, 12, 24, TX);
        p.rect(0, 732, VW, 58, HDR);
        p.rect(0, 732, VW, 2, LINE);
        boolean off = phase == Phase4.OFF;
        TabletView.Result r = view.result();
        String head;
        int hc;
        if (off) {
            head = "POWER OFF";
            hc = DIM2;
        } else if (phase == Phase4.READING || tick - phaseTick < 0) {
            head = "READING ID";
            hc = WARN;
        } else if (r == TabletView.Result.ACCEPTED) {
            head = "ID ACCEPTED";
            hc = OK;
        } else if (r == TabletView.Result.NO_ID) {
            head = "NO ID";
            hc = AL;
        } else {
            head = "ACCESS DENIED";
            hc = AL;
        }
        p.centre(head, VW / 2, 230, 64, hc);
        if (phase == Phase4.READING) {
            p.bar(275, 340, 520, Math.min(1, (tick - phaseTick) / (double) READ_TICKS), 36, WARN, -1);
        } else if (!off && r != TabletView.Result.NO_ID) {
            p.block("ID CHECK", 255, 330, 560, r == TabletView.Result.DENIED ? 190 : 150);
            p.row("NAME", view.name().toUpperCase(Locale.ROOT), TX, 275, 366, 520);
            p.row("JOB", view.job().toUpperCase(Locale.ROOT), TX, 275, 410, 520);
            if (r == TabletView.Result.DENIED) p.row("AUTHORISED", kind.holder(), AL, 275, 454, 520);
        }
        boolean button = off || r != TabletView.Result.ACCEPTED && phase == Phase4.RESULT && tick - phaseTick >= 0;
        if (button) {
            int bx = 345;
            int by = off ? 330 : 560;
            p.button("power", "", bx, by, 380, 112, 0, 34);
            p.centre("POWER ON", bx + 215, by + 38, 34, TX);
            icon(p, bx + 60, by + 56);
        }
        p.outline(VW - 110, 746, 98, 32, 2, DIM);
        p.centre(off ? "OFF" : "ID CHECK", VW - 61, 755, 13, DIM2);
    }

    private void icon(TabletPaint p, int cx, int cy) {
        int r = 24;
        int t = 6;
        p.rect(cx - t / 2, cy - r - 4, t, r + 4, TX);
        for (int a = 40; a <= 320; a += 6) {
            double rad = Math.toRadians(a);
            int x = (int) (cx + Math.sin(rad) * r);
            int y = (int) (cy - Math.cos(rad) * r);
            p.rect(x - t / 2, y - t / 2, t, t, TX);
        }
    }

    private int cooldown() {
        return Math.max(0, view.cooldown() - (tick - viewTick));
    }

    private void announce(TabletPaint p, int y) {
        p.block("PRIORITY ANNOUNCEMENT", 12, y, 704, 662);
        p.rect(25, y + 38, 678, 558, FBG);
        p.outline(25, y + 38, 678, 558, 2, typing ? LINE : DIM);
        p.hits.add(new TabletPaint.Hit("box", 25, y + 38, 678, 558));
        if (text.isEmpty() && !typing) p.text("CLICK TO ENTER TEXT", 42, y + 56, 24, DIM);
        else {
            String shown = text + (typing && tick / 8 % 2 == 0 ? "_" : "");
            int line = 0;
            for (String l : wrap(p, shown, 640, 24)) p.text(l, 42, y + 52 + line++ * 34, 24, FV);
        }
        p.text("CHARACTERS", 25, y + 618, 13, DIM2);
        p.text(text.length() + " / " + BannerTiming.ANNOUNCEMENT_LIMIT, 140, y + 608, 22, FV);
        p.button("clear", "CLEAR", 486, y + 604, 108, 44, text.isEmpty() ? 2 : 0, 16);
        boolean can = text.strip().length() >= BannerTiming.MIN_MESSAGE && cooldown() == 0;
        p.button("send", "SEND", 603, y + 604, 96, 44, can ? 3 : 2, 16);
        p.block("LIMIT", 728, y, 330, 226);
        int cd = cooldown();
        if (cd > 0) {
            p.text("NEXT ANNOUNCEMENT", 741, y + 40, 13, DIM2);
            p.right(TabletPaint.clock((cd + 19) / 20), 1045, y + 66, 54, WARN);
            p.bar(741, y + 140, 304, 1 - cd / 600.0, 30, WARN, -1);
        } else {
            p.text("SEND LIMIT", 741, y + 40, 13, DIM2);
            p.right("READY", 1045, y + 70, 34, OK);
        }
        List<String[]> history = view.history();
        p.block("ANNOUNCEMENT HISTORY", 728, y + 238, 330, 424);
        int hy = y + 270;
        for (String[] h : history) {
            p.text(h[0], 741, hy, 12, DIM2);
            int ly = hy + 16;
            int lines = 0;
            for (String l : wrap(p, h[1], 300, 15)) {
                if (lines++ >= 3) break;
                p.text(l, 741, ly, 15, TX);
                ly += 19;
            }
            hy = ly + 6;
            p.rect(741, hy - 4, 304, 1, DIM);
            if (hy > y + 620) break;
        }
    }

    private static List<String> wrap(TabletPaint p, String s, int w, float px) {
        List<String> out = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.split(" ", -1)) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (p.width(next, px) > w && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else line = new StringBuilder(next);
        }
        out.add(line.toString());
        return out;
    }

    private void evacuation(TabletPaint p, int y) {
        Snapshot s = ClientState.get();
        int state = view.evacState();
        boolean transfer = s.evacTransfer();
        String[] words = {"NOT CALLED", transfer ? "CREW TRANSFER" : "EVACUATION", "DISABLED", "TRAIN DEPARTED"};
        int[] cols = {3, 2, 2, 1};
        p.field("STATE", 12, y + 20, 340, 58, words[state], "", state == 0 ? 0 : cols[state], 26);
        String right = state == 1 || state == 3 ? "" : state == 2 ? "DISABLED" : "ENABLED";
        if (state == 0 || state == 2) p.field("CALLING", 364, y + 20, 340, 58, right, "", state == 2 ? 2 : 3, 26);
        p.block("DEPARTURE", 12, y + 100, 692, 562);
        if (state == 1) {
            double age = s.evacAge() + ClientState.sinceSnapshot();
            double arrive = EvacScript.arriveAt(s.evacDepartAt());
            boolean boarding = age >= arrive;
            double left = Math.max(0, (boarding ? s.evacDepartAt() : arrive) - age);
            double length = boarding ? EvacScript.BOARDING : arrive;
            p.text(boarding ? "TRAIN DEPARTS IN" : "TRAIN ARRIVES IN", 25, y + 160, 13, DIM2);
            p.right(TabletPaint.clock((int) Math.ceil(left)), 690, y + 134, 76, AL);
            p.bar(25, y + 230, 664, 1 - left / Math.max(1, length), 40, AL, -1);
            p.row("ARRIVAL WINDOW", TabletPaint.clock((int) arrive), TX, 25, y + 290, 664);
            p.row("RECALL", !transfer && age < EvacScript.recallCloses(s.evacDepartAt()) ? "OPEN" : "CLOSED", TX, 25, y + 330, 664);
        } else if (state == 3) {
            p.text("TRAIN", 25, y + 160, 13, DIM2);
            p.right("DEPARTED", 690, y + 144, 54, WARN);
        } else if (view.voteOpen()) {
            p.text("CREW TRANSFER VOTE OPEN", 25, y + 160, 13, DIM2);
            p.row("FOR", String.valueOf(view.votesYes()), TX, 25, y + 190, 664);
            p.row("AGAINST", String.valueOf(view.votesNo()), TX, 25, y + 230, 664);
            p.row("TIME LEFT", TabletPaint.clock(view.voteLeft()), WARN, 25, y + 270, 664);
            p.row("ONLINE", String.valueOf(view.online()), TX, 25, y + 310, 664);
        } else {
            p.text("CREW TRANSFER VOTE SCHEDULE", 25, y + 130, 13, DIM2);
            for (int i = 0; i < SCHEDULE.length; i++) p.row(String.valueOf(i + 1) + "   VOTE", SCHEDULE[i], TX, 25, y + 160 + i * 44, 664);
            p.row("5   FORCED", "04:30:00", TX, 25, y + 160 + SCHEDULE.length * 44, 664);
        }
        p.block("WINDOW BY CODE", 716, y + 20, 342, 330);
        AlertCode current = AlertCode.values()[Math.min(view.alert(), AlertCode.values().length - 1)];
        int ry = y + 54;
        for (AlertCode c : AlertCode.values()) {
            if (c == AlertCode.DELTA || c == AlertCode.ALPHA) continue;
            if (c == current) p.rect(726, ry - 4, 322, 32, BTN_ON);
            p.text(c.word().toUpperCase(Locale.ROOT), 740, ry + 4, 15, c == current ? 0xFFFFFFFF : TX);
            p.right(EvacTiming.minutes(c) + ":00", 1038, ry + 4, 15, c == current ? 0xFFFFFFFF : FV);
            ry += 38;
        }
    }

    private void crew(TabletPaint p, int y) {
        p.button("mode:0", "ROSTER", 12, y, 122, 44, crewMode == 0 ? 1 : 0, 16);
        p.button("mode:1", "SLOTS", 144, y, 106, 44, crewMode == 1 ? 1 : 0, 16);
        if (crewMode == 0) {
            List<String[]> crew = view.crew();
            int pages = Math.max(1, (crew.size() + ROWS - 1) / ROWS);
            crewPage = Math.min(crewPage, pages - 1);
            p.block("ROSTER", 12, y + 56, 730, 606);
            p.text("PAGE " + (crewPage + 1) + " OF " + pages, 620, y + 62, 13, DIM2);
            p.rect(14, y + 82, 726, 24, HDR);
            p.text("NAME", 24, y + 88, 12, LINE);
            p.text("JOB", 190, y + 88, 12, LINE);
            p.text("DEPARTMENT", 450, y + 88, 12, LINE);
            p.text("STATUS", 640, y + 88, 12, LINE);
            for (int i = 0; i < ROWS; i++) {
                int idx = crewPage * ROWS + i;
                if (idx >= crew.size()) break;
                String[] c = crew.get(idx);
                int ry = y + 112 + i * 34;
                p.text(c[0], 24, ry + 8, 17, TX);
                p.text(c[1], 190, ry + 8, 17, DIM2);
                p.text(c[2], 450, ry + 8, 17, DIM2);
                p.stat(c[3], 730, ry + 5, c[3].equals("ACTIVE") ? OK : DIM);
                p.rect(14, ry + 33, 726, 1, 0xFF2A1F0E);
            }
            p.button("prev", "PREV", 754, y + 56, 90, 40, crewPage > 0 ? 0 : 2, 15);
            p.button("next", "NEXT", 854, y + 56, 90, 40, crewPage < pages - 1 ? 0 : 2, 15);
            p.block("CREW", 754, y + 106, 304, 200);
            p.row("ONLINE", String.valueOf(view.online()), FV, 766, y + 140, 280);
            p.row("ROSTER", String.valueOf(crew.size()), FV, 766, y + 184, 280);
        } else {
            List<String[]> slots = view.slots();
            int half = (slots.size() + 1) / 2;
            for (int col = 0; col < 2; col++) {
                int x = 12 + col * 530;
                p.block("SLOTS", x, y + 56, 518, 606);
                for (int i = 0; i < half; i++) {
                    int idx = col * half + i;
                    if (idx >= slots.size()) break;
                    String[] sl = slots.get(idx);
                    int held = Integer.parseInt(sl[1]);
                    int cap = Integer.parseInt(sl[2]);
                    int ry = y + 96 + i * 46;
                    p.text(sl[0], x + 12, ry + 10, 17, TX);
                    boolean open = held == 0;
                    boolean full = cap >= 0 && held >= cap;
                    p.right(held + " / " + (cap < 0 ? "-" : String.valueOf(cap)), x + 390, ry + 10, 17, open ? AL : full ? OK : FV);
                    if (cap > 0) p.bar(x + 404, ry + 10, 102, held / (double) cap, 6, full ? OK : WATER, -1);
                    p.rect(x + 8, ry + 38, 502, 1, 0xFF2A1F0E);
                }
            }
        }
    }

    private void alerts(TabletPaint p, int y) {
        p.block("LOCKDOWN", 12, y, 730, 662);
        p.rect(14, y + 26, 726, 24, HDR);
        p.text("DISTRICT", 24, y + 32, 12, LINE);
        p.text("LOCKDOWN", 640, y + 32, 12, LINE);
        CommsSection[] sections = CommsSection.values();
        for (int i = 0; i < sections.length; i++) {
            int ry = y + 58 + i * 50;
            p.text(sections[i].label().toUpperCase(Locale.ROOT), 24, ry + 14, 20, TX);
            if (CommsSection.locked(view.lockMask(), sections[i])) p.stat("LOCKED", 730, ry + 12, AL);
            else p.right("--", 730, ry + 14, 20, DIM2);
            p.rect(14, ry + 48, 726, 1, 0xFF2A1F0E);
        }
        AlertCode code = AlertCode.values()[Math.min(view.alert(), AlertCode.values().length - 1)];
        p.block("ALERT CODE", 754, y, 304, 262);
        p.centre(code.word().toUpperCase(Locale.ROOT), 906, y + 56, 44, 0xFF000000 | (code == AlertCode.EPSILON ? 0xFF3B30 : code.rgb()));
        p.row("SET BY", view.alertBy().isEmpty() ? "--" : view.alertBy().toUpperCase(Locale.ROOT), FV, 766, y + 130, 280);
        int locked = Integer.bitCount(view.lockMask() & CommsSection.all());
        p.block("LOCKDOWN", 754, y + 274, 304, 388);
        p.row("DISTRICTS LOCKED", String.valueOf(locked), locked > 0 ? AL : FV, 766, y + 312, 280);
        p.row("FACILITY", locked == sections.length ? "LOCKED" : "--", FV, 766, y + 356, 280);
    }

    private void reactor(TabletPaint p, Snapshot s, int y) {
        Phase phase = Phase.values()[s.phase()];
        int fw = 354;
        ReactorTemps.Text temp = ReactorTemps.format(s.temp(), (v, u) ->
                p.width(v, 40) + (u.isEmpty() ? 0 : p.width(u, 15) + 10) <= fw - 26);
        p.field("CORE TEMPERATURE  TI-101", 12, y + 20, fw, 80, temp.value(), temp.unit(), 0, 40);
        p.field("CHAMBER PRESSURE  PI-102", 12 + fw + 12, y + 20, fw, 80, n0(s.pressure()), "KPA", s.pressure() > 6000 ? 1 : 0, 40);
        p.field("MRSA STRESS  SI-103", 12, y + 130, fw, 80, n0(s.stress()), "%", 0, 40);
        p.field("MRSA INTEGRITY  ZI-104", 12 + fw + 12, y + 130, fw, 80, n0(s.integrity()), "%", 0, 40);
        p.field("FUEL  LI-201", 12, y + 240, fw, 80, Double.isNaN(s.fuel()) ? "ERR" : n0(s.fuel()), "%", 0, 40);
        p.field("NET OUTPUT  JI-202", 12 + fw + 12, y + 240, fw, 80, n0(s.powerMw()), "MW", 0, 40);
        p.field("OVERCLOCK  SC-203", 12, y + 350, fw, 80, n0(s.overclock()), "%", 0, 40);
        p.field("CBL POWER  XC-204", 12 + fw + 12, y + 350, fw, 80, n0(s.cblPower()), "%", 0, 40);
        p.block("STATUS", 750, y, 308, 662);
        p.row("STATE", phase.display, OK, 762, y + 40, 284);
        int on = 0;
        for (int i = 0; i < ReactorConstants.CBLS; i++) if (!s.tripped(i)) on++;
        p.row("LASERS", on + " / " + ReactorConstants.CBLS, FV, 762, y + 84, 284);
        p.row("PURGE", s.purgeCooldown() > 0 ? n0(Math.ceil(s.purgeCooldown())) + " S" : "READY", s.purgeCooldown() > 0 ? WARN : OK, 762, y + 128, 284);
        p.row("GRID", s.powerSource(), FV, 762, y + 172, 284);
    }

    private void lasers(TabletPaint p, Snapshot s, int y) {
        p.block("COMBUSTION LASERS", 12, y, 730, 662);
        p.rect(14, y + 26, 726, 24, HDR);
        String[] heads = {"CBL", "STATE", "POWER", "OUTPUT", "PRESSURE", "%"};
        int[] xs = {24, 130, 270, 360, 450, 700};
        for (int i = 0; i < heads.length; i++) p.text(heads[i], xs[i], y + 32, 12, LINE);
        for (int i = 0; i < ReactorConstants.CBLS; i++) {
            int ry = y + 56 + i * 56;
            if (i == laserSel) p.rect(14, ry, 726, 54, BTN_ON);
            p.hits.add(new TabletPaint.Hit("laser:" + i, 14, ry, 726, 54));
            String st = MonitorScreens.cblState(s, i);
            double level = s.cblLevel()[i];
            double out = s.tripped(i) ? 0 : ReactorConstants.laserPercent(level);
            p.text("CBL-" + (i + 1), xs[0], ry + 16, 20, TX);
            p.stat(st, xs[1] + 100, ry + 16, st.equals("ACTIVE") || st.equals("CHARGING") ? OK : st.equals("TRIPPED") ? AL : st.equals("OFFLINE") ? DIM : WARN);
            p.text(n0(ReactorConstants.laserPercent(level)) + " %", xs[2], ry + 16, 20, TX);
            p.text(n0(out) + " %", xs[3], ry + 16, 20, TX);
            p.bar(xs[4], ry + 18, 230, s.cbl()[i] / 100.0, 20, s.cbl()[i] >= 80 ? AL : s.cbl()[i] >= 60 ? WARN : WATER, 0.8);
            p.right(n0(s.cbl()[i]), 730, ry + 16, 20, TX);
        }
        p.block(laserSel >= 0 ? "CBL-" + (laserSel + 1) : "SUMMARY", 754, y, 304, 662);
        if (laserSel >= 0) {
            double level = s.cblLevel()[laserSel];
            p.field("POWER LEVEL", 766, y + 54, 280, 50, String.valueOf(dev.mirny.zarya.panel.PanelDefs.level(level, 5)), "", 0, 24);
            p.field("OUTPUT", 766, y + 134, 280, 50, n0(s.tripped(laserSel) ? 0 : ReactorConstants.laserPercent(level)), "%", 0, 24);
            p.field("PRESSURE", 766, y + 214, 280, 50, n0(s.cbl()[laserSel]), "%", 0, 24);
        } else {
            int on = 0;
            double peak = 0;
            for (int i = 0; i < ReactorConstants.CBLS; i++) {
                if (!s.tripped(i)) on++;
                peak = Math.max(peak, s.cbl()[i]);
            }
            p.row("ACTIVE", on + " / " + ReactorConstants.CBLS, FV, 766, y + 40, 280);
            p.row("PEAK PRESSURE", n0(peak) + " %", FV, 766, y + 84, 280);
        }
    }

    private void cooling(TabletPaint p, Snapshot s, int y) {
        p.block("COOLANT RESERVOIR", 12, y, 1046, 170);
        p.field("LEVEL  LI-302", 25, y + 56, 1020, 50, n0(s.reservoir()), "%", 0, 28);
        p.bar(25, y + 124, 1020, s.reservoir() / 100.0, 50, WATER, -1);
        p.block("PUMPS", 12, y + 182, 1046, 480);
        for (int i = 0; i < s.pumpLevel().length; i++) {
            int ry = y + 222 + i * 66;
            boolean on = s.reservoir() > 0.5;
            double flow = on ? s.pumpLevel()[i] : 0;
            p.text("PUMP C" + (i + 1), 30, ry + 14, 22, TX);
            p.stat(on ? "RUN" : "STOP", 330, ry + 14, on ? OK : DIM);
            p.bar(400, ry + 16, 520, flow / 4.0, 20, WATER, -1);
            p.right(n0(dev.mirny.zarya.panel.PanelDefs.level(s.pumpLevel()[i], 5)), 1040, ry + 12, 22, TX);
            p.rect(24, ry + 52, 1022, 1, 0xFF2A1F0E);
        }
    }

    private void power(TabletPaint p, Snapshot s, int y) {
        p.block("POWER SOURCE", 12, y, 730, 330);
        p.row("GRID SOURCE", s.powerSource(), OK, 25, y + 40, 704);
        for (int i = 0; i < 2; i++) {
            p.row("GEN " + (char) ('A' + i), (s.genRunning(i) ? "RUNNING  " : "STANDBY  ") + n0(s.genFuelLevel(i) * 100) + " %", s.genRunning(i) ? OK : FV, 25, y + 84 + i * 44, 704);
        }
        p.block("M.A.S.S. RAILS", 12, y + 342, 730, 320);
        for (int i = 0; i < 2 && i < s.massStress().length; i++) {
            p.field("RAIL " + (i + 1) + " STRESS", 25 + i * 352, y + 400, 330, 50, n0(s.massStress()[i]), "%", 0, 24);
            p.bar(25 + i * 352, y + 478, 330, s.massStress()[i] / 100.0, 24, WATER, ReactorConstants.MASS_WARN / 100.0);
        }
        p.block("GRID DEMAND", 754, y, 304, 330);
        p.field("NET OUTPUT  JI-202", 766, y + 50, 280, 50, n0(s.powerMw()), "MW", 0, 24);
        p.row("MINIMUM", n0(s.demandMw()) + " MW", FV, 766, y + 130, 280);
        p.row("STATUS", s.meetingDemand() ? "MET" : "SHORT", s.meetingDemand() ? OK : AL, 766, y + 174, 280);
    }

    private void press() {
        phase = Phase4.READING;
        phaseTick = tick;
        view = TabletView.EMPTY;
        send(TabletActionPayload.Action.POWER_ON, "");
    }

    private void click(String id) {
        if (id == null) return;
        if (id.equals("power")) {
            press();
        } else if (id.startsWith("tab:")) {
            tab = Integer.parseInt(id.substring(4));
            typing = false;
        } else if (id.equals("box")) {
            typing = true;
        } else if (id.equals("clear")) {
            text = "";
        } else if (id.equals("send")) {
            send(TabletActionPayload.Action.ANNOUNCE, text.strip());
            text = "";
            typing = false;
        } else if (id.startsWith("mode:")) {
            crewMode = Integer.parseInt(id.substring(5));
        } else if (id.equals("prev")) {
            crewPage = Math.max(0, crewPage - 1);
        } else if (id.equals("next")) {
            crewPage++;
        } else if (id.startsWith("laser:")) {
            int n = Integer.parseInt(id.substring(6));
            laserSel = laserSel == n ? -1 : n;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (closing || anim < 1) return true;
        if (button == 1) {
            lower();
            return true;
        }
        if (button == 0 && paint != null) {
            boolean wasTyping = typing;
            typing = false;
            String id = paint.hit(paint.mx, paint.my);
            click(id);
            if (id != null && id.equals("box")) typing = true;
            else if (wasTyping && id == null) typing = false;
        }
        return true;
    }

    private boolean movementKey(int key, int scan) {
        var o = Minecraft.getInstance().options;
        for (KeyMapping m : new KeyMapping[]{o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keyShift, o.keySprint}) {
            if (m.matches(key, scan)) return true;
        }
        return false;
    }

    private boolean accepts(char ch) {
        return net.minecraft.util.StringUtil.isAllowedChatCharacter(ch) && text.length() < BannerTiming.ANNOUNCEMENT_LIMIT;
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        if (typing && accepts(ch)) text += ch;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            lower();
            return true;
        }
        if (typing) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
            } else if (key == GLFW.GLFW_KEY_V && hasControlDown()) {
                String clip = Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\r\\n\\t]+", " ");
                for (char ch : clip.toCharArray()) if (accepts(ch)) text += ch;
            }
            return true;
        }
        if (movementKey(key, scan)) lower();
        return true;
    }
}
