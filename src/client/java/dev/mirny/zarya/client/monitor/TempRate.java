package dev.mirny.zarya.client.monitor;

final class TempRate {
    private static final float SAMPLE = 0.5F;
    private static final double SMOOTH = 0.25;
    private static double lastTemp = Double.NaN;
    private static float lastTime = Float.NaN;
    private static double rate;

    private TempRate() {
    }

    static synchronized double rate(double temp, float time) {
        if (Double.isNaN(temp)) return rate;
        if (Double.isNaN(lastTemp) || Float.isNaN(lastTime) || time < lastTime || time - lastTime > 30) {
            lastTemp = temp;
            lastTime = time;
            rate = 0;
            return rate;
        }
        float dt = time - lastTime;
        if (dt >= SAMPLE) {
            double now = (temp - lastTemp) / dt;
            rate += (now - rate) * SMOOTH;
            lastTemp = temp;
            lastTime = time;
        }
        return Math.abs(rate) < 0.05 ? 0 : rate;
    }

    static synchronized void reset() {
        lastTemp = Double.NaN;
        lastTime = Float.NaN;
        rate = 0;
    }
}
