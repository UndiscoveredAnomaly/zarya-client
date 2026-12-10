package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.SynthNet;
import dev.mirny.zarya.common.SynthView;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SynthLive {
    private static final Pattern ROW = Pattern.compile("syn_(heat|level|layer|layer_b|stairs|soak_bar|soak_bar_b|gas|gas_b|needle|fill|red|soak|face|phase)_(\\d+)");

    private SynthLive() {
    }

    public static boolean owns(String id) {
        return id.startsWith("syn_");
    }

    public static boolean lamp(String id, SynthView v, double time) {
        Matcher m = ROW.matcher(id);
        if (m.matches()) return row(m.group(1), Integer.parseInt(m.group(2)), v, time);
        return switch (id) {
            case "syn_overheat" -> v.overheat() && blink(time, 3);
            case "syn_cooling" -> v.overheat() || v.stage() == SynthView.SYNTH && v.dwelling();
            case "syn_pulse" -> v.pulse() > 0 && (v.pulse() > 1.5 || blink(time, 3));
            case "syn_heater_lamp" -> v.stage() == SynthView.ANNEAL && !v.vented();
            case "syn_power" -> v.powered();
            case "syn_qcc" -> v.qcc();
            case "syn_sealed" -> v.door() <= 0;
            case "syn_running" -> v.running() && (v.powered() || blink(time, 1));
            case "syn_done" -> v.qpu();
            case "syn_quench_ready", "syn_quench_ready_b" -> v.quenchReady() && blink(time, 2);
            case "syn_quench_a", "syn_quench_a_b" -> v.quenchA();
            case "syn_quench_b", "syn_quench_b_b" -> v.quenchB();
            case "syn_window" -> window(v);
            case "syn_defect" -> v.red() != 0 && blink(time, 3);
            case "syn_vent_ready" -> v.stage() == SynthView.ANNEAL && v.soak() >= 1 && !v.vented() && blink(time, 2);
            default -> false;
        };
    }

    public static boolean window(SynthView v) {
        return v.stage() == SynthView.SYNTH && v.dwelling() && v.needle() > -1 && Math.abs(v.needle()) <= v.window();
    }

    private static boolean row(String name, int k, SynthView v, double time) {
        return switch (name) {
            case "heat" -> v.overheat() ? blink(time, 3) : k < Math.ceil(v.heat() * 8 - 1e-9);
            case "level" -> k <= v.power();
            case "layer", "layer_b" -> k < v.layers();
            case "stairs" -> k < Math.ceil(v.stairs() * 6 - 1e-9);
            case "soak_bar", "soak_bar_b" -> k < Math.ceil(v.soak() * 8 - 1e-9);
            case "gas", "gas_b" -> k < Math.ceil(v.gas() * 5 - 1e-9);
            case "needle" -> v.stage() == SynthView.SYNTH && v.dwelling() && v.needle() > -1 && k == (int) Math.round((v.needle() + 1) / 2 * 10);
            case "fill" -> k < Math.ceil(SynthNet.count(v.filled()) / (double) SynthNet.CELLS * 12 - 1e-9);
            case "red" -> k < SynthNet.count(v.red());
            case "soak" -> k < Math.ceil(v.soak() * 10 - 1e-9);
            case "face" -> faceRed(v.red(), k);
            case "phase" -> v.stage() == SynthView.SYNTH + k || k == 0 && v.stage() == SynthView.INTRO && blink(time, 2);
            default -> false;
        };
    }

    public static boolean faceRed(long red, int face) {
        for (int i = 0; i < SynthNet.CELLS; i++) if (SynthNet.face(i) == face && SynthNet.has(red, i)) return true;
        return false;
    }

    public static double dial(String id, SynthView v, double time) {
        return switch (id) {
            case "syn_heat_needle" -> v.heat();
            case "syn_field_needle" -> v.power() / (double) (SynthView.NOTCHES - 1);
            case "syn_door_needle" -> v.door();
            case "syn_temp_needle", "syn_temp_needle_b" -> Math.max(0, Math.min(1, v.temp()));
            case "syn_align_needle" -> v.dwelling() && v.needle() > -1 ? (v.needle() + 1) / 2 : 0.5;
            case "syn_grid_needle" -> v.stage() == SynthView.LATTICE ? v.power() / (double) (SynthView.NOTCHES - 1) : 0;
            default -> Double.NaN;
        };
    }

    private static boolean blink(double time, double hz) {
        return ((long) Math.floor(time * hz * 2) & 1) == 0;
    }
}
