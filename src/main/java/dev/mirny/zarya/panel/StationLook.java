package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.AlarmSound;
import dev.mirny.zarya.common.Annunciator;
import dev.mirny.zarya.common.PlantControl;
import dev.mirny.zarya.common.PlantFlag;
import dev.mirny.zarya.common.PlantPanel;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.ToDoubleFunction;

public final class StationLook {
    public static final double PURGE_ACTIVE = 114;
    public static final String PRESET = "aprm_";
    public static final double APRM_ERR = 10_000;
    public static final double ENDLESS = 998;
    private static final double STOPPED = 1;
    private static final String[] MACHINES = {"LP_A", "LP_B", "HP_A", "HP_B", "P_101", "P_102", "P_103", "P_201", "P_202", "P_203"};
    private static final double FLASHES = 3;
    private static final String[] MODES = {"0 OFFLINE", "1 INJECTION", "2 RAMP UP", "3 RUN"};

    private StationLook() {
    }

    public static boolean powered(PlantPanel panel, PlantView v) {
        return panel == PlantPanel.EMERGENCY || panel == PlantPanel.ELECTRICAL || v.is(PlantFlag.BUS_ESSENTIAL);
    }

    public static boolean flash(double seconds) {
        return ((long) Math.floor(seconds * 2 * FLASHES) & 1) == 0;
    }

    public static boolean tile(PlantPanel panel, Annunciator a, PlantView v, double seconds) {
        if (!powered(panel, v)) return false;
        if (v.testing(panel)) return true;
        if (!v.alarm(a)) return false;
        return a.colour == Annunciator.Colour.BLUE || v.acked(panel, a) || flash(seconds);
    }

    public static Set<AlarmSound> sounds(Station station, PlantPanel panel, PlantView v) {
        Set<AlarmSound> out = EnumSet.noneOf(AlarmSound.class);
        for (Station.Tile t : ringing(station, panel, v)) out.add(t.alarm().sound);
        return out;
    }

    public static List<Station.Tile> ringing(Station station, PlantPanel panel, PlantView v) {
        List<Station.Tile> out = new ArrayList<>();
        if (!powered(panel, v)) return out;
        for (Station.Tile t : station.tiles()) {
            Annunciator a = t.alarm();
            if (a.sound != AlarmSound.NONE && v.alarm(a) && !v.acked(panel, a) && !v.silenced(panel, a)) out.add(t);
        }
        return out;
    }

    public static boolean lamp(Station.Lamp lamp, PlantView v, double seconds) {
        PlantControl c = lamp.control();
        Station.Colour shown = shown(c, v);
        return lamp.colour() == shown && (shown != Station.Colour.RED || !v.blocked(c) || flash(seconds));
    }

    private static Station.Colour shown(PlantControl c, PlantView v) {
        if (c == PlantControl.PURGE_A || c == PlantControl.PURGE_B) {
            double left = v.get(c == PlantControl.PURGE_A ? PlantValue.PURGE_A_LEFT : PlantValue.PURGE_B_LEFT);
            return left > PURGE_ACTIVE ? Station.Colour.GREEN : left > 0 ? Station.Colour.AMBER : Station.Colour.RED;
        }
        if (c == PlantControl.ADS_INHIBIT) return v.get(c) == 1 ? Station.Colour.RED : v.get(c) == PlantControl.AUTO_COOLING ? Station.Colour.AMBER : Station.Colour.GREEN;
        int vent = c.ordinal() - PlantControl.VENT_1.ordinal();
        if (vent >= 0 && vent < 6) return ((int) v.get(PlantValue.VENT_BITS) & 1 << vent) != 0 ? Station.Colour.GREEN : Station.Colour.RED;
        if (c.kind == PlantControl.Kind.AUTO) {
            return switch (v.get(c)) {
                case 1 -> Station.Colour.GREEN;
                case PlantControl.AUTO_COOLING -> Station.Colour.AMBER;
                default -> Station.Colour.RED;
            };
        }
        PlantFlag run = running(c);
        boolean on = run == null ? v.get(c) == 1 : run.in(v.flags());
        return on && !v.blocked(c) ? Station.Colour.GREEN : Station.Colour.RED;
    }

    public static boolean lit(Station.Spot spot, PlantView v) {
        return spot.id().startsWith(PRESET) && Math.abs(v.get(PlantValue.APRM_SETPOINT) - Integer.parseInt(spot.id().substring(PRESET.length()))) < 0.005;
    }

    private static PlantFlag running(PlantControl c) {
        int lp = c.ordinal() - PlantControl.LP_A_STARTER.ordinal();
        if (lp >= 0 && lp < 4) return PlantFlag.values()[PlantFlag.LP_A_RUN.ordinal() + lp];
        int pump = c.ordinal() - PlantControl.P_101_STARTER.ordinal();
        if (pump >= 0 && pump < 6) return PlantFlag.values()[PlantFlag.P_101_RUN.ordinal() + pump];
        if (c == PlantControl.TURBINE_START) return PlantFlag.TURBINE_RUNNING;
        if (c == PlantControl.COOLER_FANS) return PlantFlag.FANS_RUN;
        return null;
    }

    public static boolean light(Station.Light light, PlantView v) {
        boolean battery = v.is(PlantFlag.ON_BATTERY);
        Station.Colour shown = switch (light.name()) {
            case "FACILITY BUS" -> bus(v.is(PlantFlag.BUS_FACILITY), battery && v.get(PlantControl.BREAKER_52E2) == 1);
            case "STARTUP TRANSFORMER" -> bus(v.is(PlantFlag.TRANSFORMER), v.get(PlantValue.TRANSFORMER_LOAD) > 90);
            case "MASS" -> v.is(PlantFlag.MASS_ONLINE) ? Station.Colour.GREEN
                    : v.is(PlantFlag.CORE_LIT) && !v.is(PlantFlag.MASS_TRIPPED) ? Station.Colour.AMBER : Station.Colour.RED;
            case "BUS A" -> bus(v.is(PlantFlag.BUS_A), false);
            case "BUS B" -> bus(v.is(PlantFlag.BUS_B), false);
            case "SAFETY BUS" -> bus(v.is(PlantFlag.BUS_SAFETY), v.get(PlantControl.BREAKER_52G1) == 1);
            case "GENERATORS" -> v.is(PlantFlag.GENERATORS) ? Station.Colour.GREEN
                    : v.is(PlantFlag.GENERATORS_RUNNING) ? Station.Colour.AMBER : Station.Colour.RED;
            case "ESSENTIAL BUS" -> bus(v.is(PlantFlag.BUS_ESSENTIAL), battery);
            case "LP COMP. A" -> bus(v.is(PlantFlag.LP_A_RUN), false);
            case "LP COMP. B" -> bus(v.is(PlantFlag.LP_B_RUN), false);
            case "HP COMP. A" -> bus(v.is(PlantFlag.HP_A_RUN), false);
            case "HP COMP. B" -> bus(v.is(PlantFlag.HP_B_RUN), false);
            case "P-101" -> bus(v.is(PlantFlag.P_101_RUN), false);
            case "P-102" -> bus(v.is(PlantFlag.P_102_RUN), false);
            case "P-103" -> bus(v.is(PlantFlag.P_103_RUN), false);
            case "P-201" -> bus(v.is(PlantFlag.P_201_RUN), false);
            case "P-202" -> bus(v.is(PlantFlag.P_202_RUN), false);
            case "P-203" -> bus(v.is(PlantFlag.P_203_RUN), false);
            case "GAS STORAGE" -> bus(v.is(PlantFlag.BUS_A), false);
            case "FLOOD PUMPS", "VENTS" -> bus(v.is(PlantFlag.BUS_SAFETY), false);
            case "FUEL PUMPS", "STARTER MOTORS", "GEN. CONTROLS" -> bus(v.is(PlantFlag.BUS_ESSENTIAL) && v.get(PlantControl.START_CIRCUIT) == 1, false);
            default -> bus(v.is(PlantFlag.BUS_ESSENTIAL), false);
        };
        return shown == light.colour();
    }

    private static Station.Colour bus(boolean live, boolean warn) {
        return !live ? Station.Colour.RED : warn ? Station.Colour.AMBER : Station.Colour.GREEN;
    }

    public static double number(Station.Read read, ToDoubleFunction<PlantValue> v) {
        return switch (read.value()) {
            case "RETURN_K" -> Math.max(v.applyAsDouble(PlantValue.RECEIVER_K), v.applyAsDouble(PlantValue.DRUM_K));
            case "CODE", "BUS_SAFETY" -> 0;
            default -> v.applyAsDouble(PlantValue.valueOf(read.value()));
        };
    }

    public static String text(Station.Read read, PlantView view, ToDoubleFunction<PlantValue> v) {
        double x = number(read, v);
        if (read.value().equals("CORE_FUEL") && x < 0) return "ERR";
        if (read.value().equals("APRM") && x >= APRM_ERR) return "ERR";
        if (read.value().equals("CORE_KK") && x >= 1e6) return read.bar() ? "ERR" : x >= 1e9 ? String.format(Locale.ROOT, "%,.1f TK", x / 1e9) : String.format(Locale.ROOT, "%,.1f GK", x / 1e6);
        PlantValue set = x < STOPPED && !read.bar() ? setting(read.value(), view) : null;
        if (set != null) return String.format(Locale.ROOT, "SET %.0f %%", view.get(set));
        return switch (read.format()) {
            case "mode" -> MODES[Math.max(0, Math.min(3, view.mode()))];
            case "live" -> view.is(PlantFlag.BUS_SAFETY) ? "LIVE" : "DEAD";
            case "period" -> x >= ENDLESS ? "INFINITY" : String.format(Locale.ROOT, "%.0f s", x);
            case "seconds" -> x >= ENDLESS ? "INFINITY" : String.format(Locale.ROOT, "%.1f", x);
            case "code" -> code((int) view.get(PlantValue.CODE_ENTRY));
            default -> {
                String s = String.format(Locale.ROOT, read.format(), x);
                yield s.equals("-0") || s.equals("+0") ? "0" : s;
            }
        };
    }

    private static PlantValue setting(String value, PlantView view) {
        if (value.equals("FAN")) return view.is(PlantFlag.FANS_RUN) ? null : PlantValue.SET_FAN;
        for (int i = 0; i < MACHINES.length; i++) {
            if (value.equals(MACHINES[i])) return PlantFlag.values()[PlantFlag.LP_A_RUN.ordinal() + i].in(view.flags()) ? null : PlantValue.values()[PlantValue.SET_LP_A.ordinal() + i];
        }
        return null;
    }

    private static String code(int entry) {
        String typed = Integer.toString(Math.max(1, entry)).substring(1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 4; i++) out.append(i > 0 ? " " : "").append(i < typed.length() ? typed.charAt(i) : '-');
        return out.toString();
    }

    public static float fill(Station.Read read, double x) {
        return (float) Math.max(0, Math.min(1, (x - read.lo()) / (read.hi() - read.lo())));
    }
}
