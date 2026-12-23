package dev.mirny.zarya.common;

import java.util.List;
import java.util.Locale;

public record ShiftResult(int number, Grade grade, long total, long budget, List<Line> lines) {
    public record Line(String id, String label, long dollars) {
    }

    public ShiftResult withGrade(Grade other) {
        return new ShiftResult(number, other, total, budget, lines);
    }

    public long sum() {
        long sum = 0;
        for (Line line : lines) sum += line.dollars;
        return sum;
    }

    public static String money(long dollars) {
        String digits = String.format(Locale.ROOT, "%,d", Math.abs(dollars));
        return (dollars < 0 ? "-$" : "$") + digits;
    }
}
