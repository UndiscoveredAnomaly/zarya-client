package dev.mirny.zarya.common;

public final class ShiftEndTimeline {
    public static final double FADE = 1.5;
    public static final double CREDITS_HEAD = 1.8;
    public static final double CREDIT_STEP = 0.55;
    public static final double CREDITS_TAIL = 1.5;
    public static final double COUNT = 4.0;
    public static final double GRADE_PAUSE = 1.0;
    public static final double LINE_STEP = 0.45;
    public static final double LINE_TAIL = 1.0;

    private final int crew;
    private final int lines;

    public ShiftEndTimeline(int crew, int lines) {
        this.crew = Math.max(0, crew);
        this.lines = Math.max(0, lines);
    }

    public double black(double t) {
        return clamp(t / FADE);
    }

    public double creditsEnd() {
        return FADE + CREDITS_HEAD + crew * CREDIT_STEP + CREDITS_TAIL;
    }

    public int creditsShown(double t) {
        double since = t - FADE - CREDITS_HEAD + 1e-9;
        if (since < 0) return 0;
        return Math.min(crew, (int) (since / CREDIT_STEP) + 1);
    }

    public boolean creditsHeading(double t) {
        return t >= FADE + 0.4;
    }

    public boolean creditsVisible(double t) {
        return t >= FADE && t < creditsEnd();
    }

    public double creditsFade(double t) {
        double out = creditsEnd() - t;
        return clamp(Math.min((t - FADE) / 0.6, out / 0.6));
    }

    public double countProgress(double t) {
        double p = clamp((t - creditsEnd()) / COUNT);
        return 1 - Math.pow(1 - p, 3);
    }

    public double countEnd() {
        return creditsEnd() + COUNT;
    }

    public double gradeAt() {
        return countEnd() + GRADE_PAUSE;
    }

    public boolean gradeShown(double t) {
        return t >= gradeAt();
    }

    public int linesShown(double t) {
        double since = t - gradeAt() - 0.8 + 1e-9;
        if (since < 0) return 0;
        return Math.min(lines, (int) (since / LINE_STEP) + 1);
    }

    public double doneAt() {
        return gradeAt() + 0.8 + lines * LINE_STEP + LINE_TAIL;
    }

    public boolean done(double t) {
        return t >= doneAt();
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
