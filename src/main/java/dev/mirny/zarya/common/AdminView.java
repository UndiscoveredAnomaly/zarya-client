package dev.mirny.zarya.common;

public record AdminView(
        int shift, double elapsed, double quota, double delivered, double demandMw, double demandLeft,
        int period, int periods, long budget, int upgrades, int cursor, boolean armed, boolean closed,
        int startupCode, int maintenanceCode, int shutdownCode,
        int purges, int codeSaves, double sinceIncident, boolean transformerBroken, int capacitors, int crew) {

    public static final AdminView EMPTY = new AdminView(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, false, 0, 0, 0, 0, 0, 0,
            false, 4, 0);

    public AdminView withCrew(int crew) {
        return new AdminView(shift, elapsed, quota, delivered, demandMw, demandLeft, period, periods, budget, upgrades,
                cursor, armed, closed, startupCode, maintenanceCode, shutdownCode, purges, codeSaves, sinceIncident,
                transformerBroken, capacitors, crew);
    }

    public static String number(int shift) {
        return String.format(java.util.Locale.ROOT, "#%04d", shift);
    }

    public static String clock(double seconds) {
        long total = (long) Math.max(0, Math.floor(seconds));
        return String.format(java.util.Locale.ROOT, "%d:%02d:%02d", total / 3600, total / 60 % 60, total % 60);
    }
}
