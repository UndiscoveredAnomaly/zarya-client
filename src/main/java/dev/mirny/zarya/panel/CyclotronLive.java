package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.CyclotronRecipes;
import dev.mirny.zarya.common.CyclotronStates;
import dev.mirny.zarya.common.CyclotronView;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CyclotronLive {
    public static final double VACUUM_NOMINAL = 0.85;
    public static final double VACUUM_FLOOR = 0.05;

    private static final Pattern MOUNT_BAR = Pattern.compile("cyc_mountbar_(\\d)_(\\d+)");
    private static final Pattern MOUNT_LAMP = Pattern.compile("cyc_(seated|locked)_(\\d)");
    private static final Pattern ROW = Pattern.compile("cyc_(loaded|ready|heat|cool|beam|coolant|step|output|stray)_(\\d+)");
    private static final Pattern TARGET = Pattern.compile("cyc_target_(stable|normal|reactive|fusion)");

    private CyclotronLive() {
    }

    public static boolean owns(String id) {
        return id.startsWith("cyc_");
    }

    public static double progress(CyclotronView v) {
        int state = v.state();
        if (state == CyclotronStates.DONE) return 1;
        if (state != CyclotronStates.RUNNING || v.phases() <= 0) return 0;
        CyclotronRecipes.Recipe recipe = CyclotronRecipes.of(CellType.values()[Math.max(0, Math.min(CellType.values().length - 1, v.grade()))]);
        double total = recipe.seconds();
        double before = 0;
        int index = Math.min(v.phase(), recipe.phases().size() - 1);
        for (int i = 0; i < index; i++) before += recipe.phases().get(i).seconds();
        double length = recipe.phases().get(index).seconds();
        double elapsed = Math.max(0, Math.min(length, length - v.phaseLeft()));
        return total <= 0 ? 0 : Math.max(0, Math.min(1, (before + elapsed) / total));
    }

    public static int segments(double fraction, int count) {
        double f = Math.max(0, Math.min(1, fraction));
        return (int) Math.ceil(f * count - 1e-9);
    }

    public static boolean lamp(String id, CyclotronView v, double time) {
        Matcher m;
        if ((m = MOUNT_LAMP.matcher(id)).matches()) {
            int i = Integer.parseInt(m.group(2));
            return m.group(1).equals("seated") ? v.mount(i) >= 0 : v.mountLocked(i);
        }
        if ((m = MOUNT_BAR.matcher(id)).matches()) {
            int i = Integer.parseInt(m.group(1));
            int k = Integer.parseInt(m.group(2));
            if (v.mount(i) < 0) return false;
            if (v.state() == CyclotronStates.DONE) return true;
            return k < Math.max(v.state() == CyclotronStates.RUNNING ? 1 : 0, segments(progress(v), 8));
        }
        if ((m = TARGET.matcher(id)).matches()) {
            return switch (m.group(1)) {
                case "fusion" -> v.mix();
                case "stable" -> !v.mix() && v.grade() == CellType.STABLE.ordinal();
                case "normal" -> !v.mix() && v.grade() == CellType.NORMAL.ordinal();
                default -> !v.mix() && v.grade() == CellType.REACTIVE.ordinal();
            };
        }
        if ((m = ROW.matcher(id)).matches()) return row(m.group(1), Integer.parseInt(m.group(2)), v, time);
        return false;
    }

    private static boolean row(String name, int k, CyclotronView v, double time) {
        return switch (name) {
            case "loaded" -> k < v.loaded() * 4;
            case "ready" -> k < v.cells() * 4;
            case "heat" -> k < segments(Math.max(0, v.beam() - v.coolant()) / 4.0, 5);
            case "cool" -> k < segments(Math.max(0, v.coolant() - v.beam()) / 4.0, 5);
            case "beam" -> k < v.beam() * 2;
            case "coolant" -> k < v.coolant() * 2;
            case "step" -> v.state() == CyclotronStates.DONE || k < segments(progress(v), 6);
            case "output" -> k < outputSegments(v);
            default -> v.state() == CyclotronStates.FAULT ? blink(time) : k < segments(v.state() == CyclotronStates.RUNNING ? v.stray() : 0, 12);
        };
    }

    private static int outputSegments(CyclotronView v) {
        if (v.requiredMw() > 0) return (int) Math.round(12 * Math.max(0, Math.min(1, v.outputMw() / v.requiredMw())));
        return v.state() == CyclotronStates.LOCKED || v.state() == CyclotronStates.RUNNING ? 12 : 0;
    }

    private static boolean blink(double time) {
        return ((long) Math.floor(time * 4) & 1) == 0;
    }

    public static double dial(String id, CyclotronView v, double time) {
        return switch (id) {
            case "cyc_temp_needle" -> Math.max(0, Math.min(1, (v.temp() - CyclotronRecipes.AMBIENT) / (CyclotronRecipes.MAX - CyclotronRecipes.AMBIENT)));
            case "cyc_vac_needle" -> vacuum(v, time);
            default -> Double.NaN;
        };
    }

    public static double vacuum(CyclotronView v, double time) {
        return switch (v.state()) {
            case CyclotronStates.RUNNING -> Math.max(VACUUM_FLOOR, VACUUM_NOMINAL - 0.35 * v.stray() + 0.008 * Math.sin(time * 9));
            case CyclotronStates.FAULT -> Math.max(VACUUM_FLOOR, VACUUM_NOMINAL * (1 - Math.max(0, v.fault()) / CyclotronParts.BLAST_AT));
            case CyclotronStates.BROKEN -> VACUUM_FLOOR;
            default -> VACUUM_NOMINAL;
        };
    }
}
