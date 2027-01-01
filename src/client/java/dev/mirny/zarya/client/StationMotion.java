package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.common.PlantView;
import dev.mirny.zarya.panel.PanelDef;
import dev.mirny.zarya.panel.Station;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

final class StationMotion {
    static final byte ABSENT = -1;
    private static final double TURN_SECONDS = 0.13;
    private static final double PUSH_SECONDS = 0.05;
    private static final double REBAKE_SECONDS = 0.5;
    private static final Map<BlockPos, StationMotion> ALL = new ConcurrentHashMap<>();

    final Station station;
    final BlockPos origin;
    private volatile byte[] baked;
    private final byte[] target;
    private final float[][] from;
    private final double[] started;
    private final double[] until;
    double seen = -1e9;

    private StationMotion(Station station, BlockPos origin) {
        this.station = station;
        this.origin = origin;
        int n = station.spots().size();
        baked = resting(station, ClientPlant.get());
        target = baked.clone();
        from = new float[n][];
        started = new double[n];
        until = new double[n];
    }

    static StationMotion of(PanelDef def, BlockPos origin) {
        return ALL.compute(origin.immutable(), (pos, old) -> old != null && old.station == def.station() ? old : new StationMotion(def.station(), pos));
    }

    static void clear() {
        ALL.clear();
    }

    static Iterable<StationMotion> all() {
        return ALL.values();
    }

    byte[] baked() {
        return baked;
    }

    static byte[] resting(Station station, PlantView v) {
        byte[] out = new byte[station.spots().size()];
        for (int i = 0; i < out.length; i++) out[i] = station.spots().get(i).kind() == Station.Kind.NEEDLE ? ABSENT : position(station.spots().get(i), v, 0);
        return out;
    }

    private static byte position(Station.Spot s, PlantView v, int pressed) {
        if (s.kind() == Station.Kind.BUTTON) return (byte) (pressed > 0 ? 1 : 0);
        if (s.kind() == Station.Kind.BREAKER) return (byte) s.turned(v.get(s.control()), pressed);
        return (byte) (s.control() == null ? 0 : s.position(v.get(s.control())));
    }

    void update(ConsoleBE console, PlantView v, long now, double seconds) {
        seen = seconds;
        byte[] mesh = baked;
        byte[] next = null;
        for (int i = 0; i < target.length; i++) {
            Station.Spot s = station.spots().get(i);
            if (s.kind() == Station.Kind.NEEDLE || s.parts().isEmpty()) continue;
            int pressed = !console.isPressed(i, now) ? 0 : s.kind() == Station.Kind.BUTTON ? 1 : s.kind() == Station.Kind.BREAKER ? console.state(i) : 0;
            byte want = position(s, v, pressed);
            if (want != target[i]) {
                from[i] = values(i, seconds);
                target[i] = want;
                started[i] = seconds;
                until[i] = Double.MAX_VALUE;
                if (mesh[i] != ABSENT) next = put(next, mesh, i, ABSENT);
            } else if (pressed == 0 && until[i] == Double.MAX_VALUE && seconds - started[i] > length(s) + 0.05) {
                next = put(next, mesh, i, want);
                until[i] = seconds + REBAKE_SECONDS;
            }
        }
        if (next != null) {
            baked = next;
            dirty(console.def());
        }
    }

    private static byte[] put(byte[] next, byte[] mesh, int i, byte value) {
        byte[] out = next == null ? mesh.clone() : next;
        out[i] = value;
        return out;
    }

    private void dirty(PanelDef def) {
        Minecraft.getInstance().levelRenderer.setBlocksDirty(origin.getX() - def.width() + 1, origin.getY(), origin.getZ() - def.width() + 1,
                origin.getX() + def.width() - 1, origin.getY() + def.height() - 1, origin.getZ() + def.width() - 1);
    }

    boolean moving(int i, double seconds) {
        return until[i] > seconds;
    }

    private static double length(Station.Spot s) {
        return s.kind() == Station.Kind.BUTTON ? PUSH_SECONDS : TURN_SECONDS;
    }

    float[] values(int i, double seconds) {
        Station.Spot s = station.spots().get(i);
        float[] out = new float[s.parts().size()];
        double k = Math.max(0, Math.min(1, (seconds - started[i]) / length(s)));
        for (int p = 0; p < out.length; p++) {
            float to = s.parts().get(p).at(target[i]);
            out[p] = from[i] == null ? to : (float) (from[i][p] + (to - from[i][p]) * k);
        }
        return out;
    }
}
