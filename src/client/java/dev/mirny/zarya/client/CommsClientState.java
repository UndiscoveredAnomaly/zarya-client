package dev.mirny.zarya.client;

import dev.mirny.zarya.client.comms.CommsPages;
import dev.mirny.zarya.client.comms.CommsUi;
import dev.mirny.zarya.comms.CommsView;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;

final class CommsClientState {
    static final class Slot {
        final CommsPages.Model model = new CommsPages.Model();
        final CommsUi ui = new CommsUi();
        long lastSeen;
        long lastRefresh;
    }

    private static final Map<BlockPos, Slot> SLOTS = new HashMap<>();

    private CommsClientState() {
    }

    static Slot slot(BlockPos pos) {
        return SLOTS.computeIfAbsent(pos.immutable(), p -> new Slot());
    }

    static Map<BlockPos, Slot> slots() {
        return SLOTS;
    }

    static void put(BlockPos pos, CommsView view) {
        slot(pos).model.view = view;
    }

    static void drop(BlockPos pos) {
        SLOTS.remove(pos);
    }

    static CommsView view(BlockPos pos, int kind, int alert) {
        CommsView known = slot(pos).model.view;
        if (known != CommsView.EMPTY) return new CommsView(kind, known.director(), alert, known.alertBy(), known.lockMask(), known.cooldown(), known.transcript(), known.head(), known.evacState(), known.evacMinutes());
        return new CommsView(kind, false, alert, "", 0, 0, List.of(), false, CommsView.EVAC_AVAILABLE, 0);
    }
}
