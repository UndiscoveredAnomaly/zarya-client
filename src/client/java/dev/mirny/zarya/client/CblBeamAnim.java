package dev.mirny.zarya.client;

public final class CblBeamAnim {
    public static final int RINGS = 9;
    public static final double TRAVEL = 0.9;
    public static final double RING_LIFE = 1.0;
    public static final double MAX_STEP = 0.5;

    private boolean known;
    private boolean on;
    private double head = 1;
    private double tail;
    private double last;
    private float level = 1F;
    private int change;
    private final double[] born = new double[RINGS];
    private final boolean[] fired = new boolean[RINGS];

    public CblBeamAnim() {
        java.util.Arrays.fill(born, Double.NEGATIVE_INFINITY);
        java.util.Arrays.fill(fired, true);
    }

    public static double ringAt(int i) {
        return (i + 1.0) / (RINGS + 1.0);
    }

    public void update(boolean live, float beam, double now) {
        if (live) level = beam;
        if (!known) {
            known = true;
            snap(live, now);
            return;
        }
        double dt = now - last;
        last = now;
        if (dt > MAX_STEP) {
            snap(live, now);
            return;
        }
        dt = Math.max(0, dt);
        if (live != on) {
            on = live;
            change = live ? 1 : -1;
            if (live && tail >= 1) {
                head = 0;
                tail = 0;
            }
            double front = live ? head : tail;
            for (int i = 0; i < RINGS; i++) fired[i] = ringAt(i) <= front;
        }
        double step = dt / TRAVEL;
        if (live) {
            head = Math.min(1, head + step);
            tail = Math.max(0, tail - step);
        } else {
            head = Math.min(1, head + step);
            tail = Math.min(head, tail + step);
        }
        double front = live ? head : tail;
        for (int i = 0; i < RINGS; i++) {
            if (!fired[i] && front >= ringAt(i)) {
                fired[i] = true;
                born[i] = now;
            }
        }
    }

    private void snap(boolean live, double now) {
        on = live;
        change = 0;
        head = 1;
        tail = live ? 0 : 1;
        last = now;
        java.util.Arrays.fill(fired, true);
        java.util.Arrays.fill(born, Double.NEGATIVE_INFINITY);
    }

    public int takeChange() {
        int c = change;
        change = 0;
        return c;
    }

    public double head() {
        return head;
    }

    public double tail() {
        return tail;
    }

    public boolean visible() {
        return head - tail > 1e-4;
    }

    public double fade() {
        if (tail <= 0.5) return 1;
        double s = (tail - 0.5) / 0.5;
        return 1 - s * s;
    }

    public boolean ringsShowing(double now) {
        for (int i = 0; i < RINGS; i++) if (ringProgress(i, now) >= 0) return true;
        return false;
    }

    public float level() {
        return level;
    }

    public double ringProgress(int i, double now) {
        double age = now - born[i];
        if (age < 0 || age > RING_LIFE) return -1;
        return age / RING_LIFE;
    }
}
