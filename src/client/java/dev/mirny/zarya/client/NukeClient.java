package dev.mirny.zarya.client;

import dev.mirny.zarya.client.monitor.AlphaBoot;
import dev.mirny.zarya.client.monitor.AlphaTakeover;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.NukeTimeline;
import dev.mirny.zarya.common.NukeView;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;

final class NukeClient {
    private static final long PUSH_FOR = 160;
    private static final ScreenShake.Spec BLAST_SHAKE = new ScreenShake.Spec(12F, 12F, 13F, 0.22F);

    private static NukeView view = NukeView.EMPTY;
    private static long at;
    private static long pressedAt;
    private static long blastAt = -1;

    private NukeClient() {
    }

    static void accept(NukeView next) {
        long now = Util.getMillis();
        if (next.presses() != view.presses()) pressedAt = now;
        if (next.blast() && !view.blast()) detonate(now);
        view = next;
        at = now;
    }

    static void reset() {
        view = NukeView.EMPTY;
        at = 0;
        pressedAt = 0;
        blastAt = -1;
    }

    private static void detonate(long now) {
        blastAt = now;
        ScreenShakes.shake(BLAST_SHAKE, 1);
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null && !(mc.screen instanceof PauseScreen) && !(mc.screen instanceof ChatScreen)) mc.setScreen(null);
    }

    static int blastColour() {
        if (blastAt < 0) return 0;
        double since = (Util.getMillis() - blastAt) / 1000.0;
        int alpha = Math.round(NukeTimeline.cover(since) * 255);
        int shade = Math.round(NukeTimeline.white(since) * 255);
        return alpha <= 0 ? 0 : alpha << 24 | shade << 16 | shade << 8 | shade;
    }

    static NukeView view() {
        return view;
    }

    private static double since() {
        return view.armed() ? Math.min(2, (Util.getMillis() - at) / 1000.0) : 0;
    }

    private static double counted() {
        return Math.max(0, since() - view.boot());
    }

    static double left() {
        return Math.max(0, view.left() - counted());
    }

    static double armedFor() {
        return view.armedFor() + counted();
    }

    static boolean takesOver(Snapshot s) {
        return (view.armed() || s.alertCode() == AlertCode.ALPHA) && s.outcome() != Outcome.KABOOM.ordinal();
    }

    static void takeOver(Canvas c, float w, float h) {
        if (view.boot() > 0) AlphaBoot.draw(c, w, h, NukeView.BOOT_TIME - view.boot() + Math.min(view.boot(), since()));
        else AlphaTakeover.draw(c, w, h, view.armed() ? left() : -1);
    }

    static boolean pushed(String control) {
        int index = view.pressed();
        return index >= 0 && index < NukeView.CONTROLS.size() && NukeView.CONTROLS.get(index).equals(control)
                && Util.getMillis() - pressedAt < PUSH_FOR;
    }

    static boolean flipped(String control) {
        int index = NukeView.CONTROLS.indexOf(control);
        return index >= 0 && (view.flips() >> index & 1) != 0;
    }
}
