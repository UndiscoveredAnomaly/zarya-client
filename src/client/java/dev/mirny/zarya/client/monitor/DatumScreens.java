package dev.mirny.zarya.client.monitor;

public final class DatumScreens {
    public static final int FRAMES = 12;
    public static final int FRAME_PIXELS = 32;

    private static final int[] FRAME_MS = {
            200, 200, 100, 200, 200, 200, 200, 200, 200, 200, 200, 200
    };
    private static final int TOTAL_MS = total();

    private DatumScreens() {
    }

    private static int total() {
        int sum = 0;
        for (int ms : FRAME_MS) sum += ms;
        return sum;
    }

    public static int totalMs() {
        return TOTAL_MS;
    }

    public static int frameAt(float time) {
        int ms = (int) ((Math.max(0F, time) * 1000F) % TOTAL_MS);
        for (int i = 0; i < FRAMES; i++) {
            if (ms < FRAME_MS[i]) return i;
            ms -= FRAME_MS[i];
        }
        return FRAMES - 1;
    }

    public static int frameStartMs(int frame) {
        int sum = 0;
        for (int i = 0; i < frame; i++) sum += FRAME_MS[i];
        return sum;
    }

    public static boolean crashed(long pos, double bsodAge) {
        return bsodAge >= 0 && RackBsod.frame(pos, bsodAge) != MonitorBsod.Frame.EMERGENCY;
    }

    public static void drawBsod(Canvas c, long pos, int w, int h, double age, float zoom) {
        RackBsod.draw(c, pos, w, h, age, zoom);
    }
}
