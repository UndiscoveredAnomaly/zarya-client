package dev.mirny.zarya.common;

public final class ReactorHazards {
    public static final double CORE_KILL = 5;
    public static final double BEAM_KILL = 1;
    public static final int BEAM_STEPS = 14;
    public static final double REACH = BEAM_STEPS * Math.sqrt(2) + BEAM_KILL + 2;

    private ReactorHazards() {
    }

    public static boolean coreActive(Snapshot s) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) return false;
        if (s.purgeAge() >= PurgeTimeline.SHUTDOWN_AT) return false;
        if (s.lasersDisengaged() && s.shutdownAge() >= ShutdownTimeline.CORE_OUT_AT) return false;
        int meltdown = s.meltdown();
        boolean melting = meltdown != Meltdown.NONE.ordinal();
        if (meltdown == Meltdown.P4.ordinal() && p4Clock(s) >= ReactorConstants.P4_COLLAPSE_AT) return false;
        int mode = s.mode();
        boolean starting = mode == Mode.STARTUP.ordinal() && !melting;
        return mode == Mode.RUNNING.ordinal() || starting && StartupTimeline.coreLit(s.startupAge())
                || melting && mode != Mode.OFFLINE.ordinal();
    }

    public static boolean laserOn(Snapshot s, int laser) {
        if (s.outcome() == Outcome.KABOOM.ordinal()) return false;
        int meltdown = s.meltdown();
        if (meltdown == Meltdown.P4.ordinal() && CblDeathTimes.dead(laser, p4Clock(s))) return false;
        boolean melting = meltdown != Meltdown.NONE.ordinal();
        int mode = s.mode();
        double startupAge = s.startupAge();
        if (mode == Mode.STARTUP.ordinal() && !melting && startupAge >= 0 && startupAge < StartupTimeline.fireAt(laser)) return false;
        if (mode == Mode.OFFLINE.ordinal()) return false;
        if (mode == Mode.STALLING.ordinal() && !melting) return false;
        if (s.purgeAge() >= PurgeTimeline.OVERRIDE_AT || s.lasersDisengaged()) return false;
        return !s.tripped(laser);
    }

    public static double p4Clock(Snapshot s) {
        return ReactorConstants.P4_LENGTH - s.stageTimer();
    }

    public static double[] beamOffset(int laser) {
        String code = ReactorConstants.BREAKER_CODES[laser];
        double x = 0;
        double z = 0;
        switch (code.charAt(0)) {
            case 'N' -> z = -BEAM_STEPS;
            case 'E' -> x = BEAM_STEPS;
            case 'S' -> z = BEAM_STEPS;
            default -> x = -BEAM_STEPS;
        }
        return new double[]{x, code.charAt(1) == 'U' ? BEAM_STEPS : -BEAM_STEPS, z};
    }

    public static double beamDistance(int laser, double cx, double cy, double cz,
                                      double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double[] o = beamOffset(laser);
        double lo = 0;
        double hi = 1;
        for (int i = 0; i < 40; i++) {
            double a = lo + (hi - lo) / 3;
            double b = hi - (hi - lo) / 3;
            double da = CollapseEnding.boxDistance(cx + o[0] * a, cy + o[1] * a, cz + o[2] * a, minX, minY, minZ, maxX, maxY, maxZ);
            double db = CollapseEnding.boxDistance(cx + o[0] * b, cy + o[1] * b, cz + o[2] * b, minX, minY, minZ, maxX, maxY, maxZ);
            if (da < db) hi = b;
            else lo = a;
        }
        double t = (lo + hi) / 2;
        return CollapseEnding.boxDistance(cx + o[0] * t, cy + o[1] * t, cz + o[2] * t, minX, minY, minZ, maxX, maxY, maxZ);
    }
}
