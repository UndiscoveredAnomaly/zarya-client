package dev.mirny.zarya.common;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

public final class CrossingTracker {
    public static final int SPOTS = 3;
    public static final int OFF = 0;
    public static final int CAUTION = 1;
    public static final int DANGER = 2;

    private static final int YELLOW = 0;
    private static final int RED = 1;
    private static final int CLEAR = 2;

    public record Saved(UUID train, int zone, boolean forward, int occupied, int[] entry, int heading) {
    }

    private static final class Pass {
        int zone;
        boolean forward;
        final boolean[] on = new boolean[SPOTS];
        final int[] entry = new int[SPOTS];
        int heading;

        int level() {
            if (on[RED] || on[CLEAR] || zone == 2) return DANGER;
            return forward && (on[YELLOW] || zone == 1) ? CAUTION : OFF;
        }

        boolean finished() {
            return !on[YELLOW] && !on[RED] && !on[CLEAR] && (zone == 0 || zone == SPOTS);
        }
    }

    private final Map<UUID, Pass> passes = new HashMap<>();

    public int level() {
        int level = OFF;
        for (Pass pass : passes.values()) level = Math.max(level, pass.level());
        return level;
    }

    public boolean update(UUID train, boolean[] now, int direction) {
        Pass pass = passes.get(train);
        if (pass == null) {
            if (!now[YELLOW] && !now[RED] && !now[CLEAR]) return false;
            pass = new Pass();
            pass.zone = now[YELLOW] ? 0 : now[RED] ? 1 : SPOTS;
            pass.forward = pass.zone != SPOTS;
            passes.put(train, pass);
        }
        boolean changed = false;
        if (direction != 0 && direction != pass.heading) {
            pass.heading = direction;
            changed = true;
        }
        for (int i = 0; i < SPOTS; i++) {
            if (now[i] && !pass.on[i]) {
                pass.on[i] = true;
                pass.entry[i] = pass.heading;
                changed = true;
            }
        }
        for (int left = SPOTS; left > 0; left--) {
            int spot = nextReleased(pass, now);
            if (spot < 0) break;
            release(pass, spot);
            changed = true;
        }
        if (pass.finished()) {
            passes.remove(train);
            changed = true;
        }
        return changed;
    }

    private static int nextReleased(Pass pass, boolean[] now) {
        int any = -1;
        for (int i = 0; i < SPOTS; i++) {
            if (!pass.on[i] || now[i]) continue;
            if (pass.zone == i || pass.zone == i + 1) return i;
            any = i;
        }
        return any;
    }

    private static void release(Pass pass, int spot) {
        pass.on[spot] = false;
        boolean turnedBack = pass.entry[spot] != 0 && pass.heading != 0 && pass.entry[spot] != pass.heading;
        if (turnedBack) return;
        if (pass.zone <= spot) {
            pass.forward = true;
            pass.zone = spot + 1;
        } else {
            pass.forward = false;
            pass.zone = spot;
        }
    }

    public boolean keepOnly(Predicate<UUID> alive) {
        return passes.keySet().removeIf(train -> !alive.test(train));
    }

    public java.util.List<Saved> save() {
        java.util.List<Saved> out = new java.util.ArrayList<>();
        passes.forEach((train, pass) -> {
            int bits = 0;
            for (int i = 0; i < SPOTS; i++) if (pass.on[i]) bits |= 1 << i;
            out.add(new Saved(train, pass.zone, pass.forward, bits, pass.entry.clone(), pass.heading));
        });
        return out;
    }

    public void restore(Saved saved) {
        Pass pass = new Pass();
        pass.zone = Math.clamp(saved.zone(), 0, SPOTS);
        pass.forward = saved.forward();
        pass.heading = saved.heading();
        for (int i = 0; i < SPOTS; i++) {
            pass.on[i] = (saved.occupied() >> i & 1) != 0;
            if (i < saved.entry().length) pass.entry[i] = saved.entry()[i];
        }
        passes.put(saved.train(), pass);
    }
}
