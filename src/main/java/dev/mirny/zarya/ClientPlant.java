package dev.mirny.zarya;

import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;

public final class ClientPlant {
    private static final double GLIDE = 0.06;
    private static volatile PlantView view = PlantView.EMPTY;
    private static volatile float[] before = PlantView.EMPTY.values();
    private static volatile long received = System.nanoTime();

    private ClientPlant() {
    }

    public static PlantView get() {
        return view;
    }

    public static void set(PlantView next) {
        float[] shown = new float[PlantValue.COUNT];
        for (int i = 0; i < shown.length; i++) shown[i] = glide(i);
        before = shown;
        received = System.nanoTime();
        view = next;
    }

    public static void reset() {
        before = PlantView.EMPTY.values();
        view = PlantView.EMPTY;
    }

    public static float shown(PlantValue v) {
        return v == PlantValue.PHASE ? angle() : glide(v.ordinal());
    }

    private static double part() {
        return Math.min(1, (System.nanoTime() - received) / 1e9 / GLIDE);
    }

    private static float glide(int i) {
        float a = before[i];
        return (float) (a + (view.values()[i] - a) * part());
    }

    private static float angle() {
        int i = PlantValue.PHASE.ordinal();
        double a = before[i];
        double turn = ((view.values()[i] - a + 180) % 360 + 360) % 360 - 180;
        return (float) (a + turn * part());
    }
}
