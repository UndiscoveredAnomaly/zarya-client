package dev.mirny.zarya.access;

import java.util.EnumMap;
import java.util.Map;

public final class JobPrefs {
    public enum Level {
        NEVER, LOW, MEDIUM, HIGH;

        public static Level of(int ordinal) {
            Level[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NEVER;
        }
    }

    public static final IdJob DEFAULT_FALLBACK = IdJob.FACILITY_TECHNICIAN;

    private final Map<IdJob, Level> levels = new EnumMap<>(IdJob.class);
    private IdJob fallback = DEFAULT_FALLBACK;

    public Level level(IdJob job) {
        return levels.getOrDefault(job, Level.NEVER);
    }

    public void set(IdJob job, Level level) {
        if (level == Level.NEVER) {
            levels.remove(job);
            return;
        }
        if (level == Level.HIGH) {
            for (Map.Entry<IdJob, Level> e : levels.entrySet()) if (e.getValue() == Level.HIGH) e.setValue(Level.MEDIUM);
        }
        levels.put(job, level);
    }

    public void raise(IdJob job, Level level) {
        if (level.ordinal() > level(job).ordinal()) set(job, level);
    }

    public IdJob fallback() {
        return fallback;
    }

    public void setFallback(IdJob job) {
        fallback = job == null ? DEFAULT_FALLBACK : job;
    }

    public int count() {
        return levels.size();
    }

    public IdJob high() {
        for (Map.Entry<IdJob, Level> e : levels.entrySet()) if (e.getValue() == Level.HIGH) return e.getKey();
        return null;
    }

    public void clear() {
        levels.clear();
        fallback = DEFAULT_FALLBACK;
    }

    public Map<IdJob, Level> all() {
        return levels;
    }
}
