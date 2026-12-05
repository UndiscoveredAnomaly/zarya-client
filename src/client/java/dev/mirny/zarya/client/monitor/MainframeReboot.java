package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Snapshot;

final class MainframeReboot {
    private MainframeReboot() {
    }

    static boolean active(Snapshot s, double bootAge) {
        return s.meltdown() == Meltdown.P3.ordinal() && (s.monitorError() >= 0 || bootAge >= 0);
    }

    static void draw(Canvas c, Snapshot s, float bootAge, int w, int h, float scale) {
        if (s.monitorError() >= 0) MiniError.draw(c, s.monitorError(), w, h);
        else MonitorBoot.drawMainframe(c, Math.max(0, bootAge), w, h, scale);
    }
}
