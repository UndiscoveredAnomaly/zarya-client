package dev.mirny.zarya.common;

import java.util.Comparator;
import java.util.List;

public record CrewRow(int id, String name, String job, SuitSensors mode, float health, String state, boolean stopped, List<Integer> damage,
                      String zone, double x, double y, double z) {
    public static final String UNKNOWN = "Unknown";
    public static final String NOWHERE = "None";
    public static final String HIDDEN = "[UNKNOWN]";
    public static final int DAMAGES = 4;

    public static final Comparator<CrewRow> WORST_FIRST = Comparator.<CrewRow>comparingInt(CrewRow::rank)
            .thenComparingDouble(CrewRow::health).thenComparing(CrewRow::name).thenComparingInt(CrewRow::id);

    public static CrewRow of(int id, String name, String job, SuitSensors mode, BodyVitals vitals, String zone, double x, double y, double z) {
        boolean state = mode.shows(SuitSensors.STATE);
        boolean place = mode.shows(SuitSensors.COORDINATES);
        boolean spot = place && !zone.equals(HIDDEN);
        List<Integer> damage = mode.shows(SuitSensors.VITALS) ? vitals.totals().subList(0, DAMAGES).stream().map(Math::round).toList() : List.of();
        return new CrewRow(id, name, job, mode, state ? Math.round(vitals.health()) : 0, state ? vitals.state() : "", state && vitals.heartStopped(), damage,
                place ? zone : "", spot ? x : 0, spot ? y : 0, spot ? z : 0);
    }

    public CrewRow withoutPosition() {
        return new CrewRow(id, name, job, mode, health, state, stopped, damage, zone, 0, 0, 0);
    }

    public boolean hidden() {
        return zone.equals(HIDDEN);
    }

    private int rank() {
        if (mode == SuitSensors.OFF) return 4;
        return switch (state) {
            case "hard_crit" -> 0;
            case BodyVitals.DEAD -> 1;
            case "soft_crit" -> 2;
            default -> 3;
        };
    }
}
