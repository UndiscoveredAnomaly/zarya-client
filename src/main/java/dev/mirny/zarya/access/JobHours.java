package dev.mirny.zarya.access;

import java.util.EnumMap;
import java.util.Map;

public final class JobHours {
    private double total;
    private double command;
    private final Map<Department, Double> byDepartment = new EnumMap<>(Department.class);

    public void add(IdJob job, double seconds, boolean acting) {
        if (seconds <= 0) return;
        total += seconds;
        byDepartment.merge(job.department(), seconds, Double::sum);
        if (JobRules.isCommandRole(job) || acting) command += seconds;
    }

    public void put(double total, double command, Map<Department, Double> departments) {
        this.total = Math.max(0, total);
        this.command = Math.max(0, command);
        byDepartment.clear();
        for (Map.Entry<Department, Double> e : departments.entrySet()) byDepartment.put(e.getKey(), Math.max(0, e.getValue()));
    }

    public double total() {
        return total;
    }

    public double command() {
        return command;
    }

    public double department(Department department) {
        return byDepartment.getOrDefault(department, 0.0);
    }

    public Map<Department, Double> departments() {
        return byDepartment;
    }
}
