package dev.mirny.zarya.common;

import java.util.List;

public record VitalsReading(String name, String time, int percent, boolean dead, boolean arrest, String diedAt, String diedAgo, int brain,
                            int brute, int burn, int toxin, int suffocation, List<Part> parts, List<Organ> organs,
                            int bloodPercent, int bloodVolume, int bloodNormal, String bloodLabel, double dose, boolean irradiated, List<String> traumas) {
    public record Wound(String name, int severity, String severityLabel, String treatment) {
    }

    public record Part(String name, int brute, int burn, int toxin, int suffocation, List<Wound> wounds) {
    }

    public record Organ(String name, String condition, int damage) {
    }
}
