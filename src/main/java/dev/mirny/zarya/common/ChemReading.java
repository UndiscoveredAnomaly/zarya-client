package dev.mirny.zarya.common;

import java.util.List;

public record ChemReading(String name, String time, boolean dead, List<Row> blood, List<Row> stomach, List<Row> skin, List<String> withdrawal) {
    public record Row(String name, int color, double units, boolean overdosing) {
    }
}
