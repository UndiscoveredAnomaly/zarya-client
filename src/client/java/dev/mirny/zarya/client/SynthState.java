package dev.mirny.zarya.client;

import dev.mirny.zarya.common.SynthView;

public final class SynthState {
    private static volatile SynthView view = SynthView.EMPTY;
    private static volatile SynthView previous = SynthView.EMPTY;
    private static volatile long arrived;

    private SynthState() {
    }

    public static void set(SynthView next) {
        previous = view;
        view = next;
        arrived = System.nanoTime();
    }

    public static SynthView get() {
        return view;
    }

    public static double blend() {
        return Math.max(0, Math.min(1, (System.nanoTime() - arrived) / 50_000_000.0));
    }

    public static double ringY() {
        return lerp(previous.ringY(), view.ringY());
    }

    public static double door() {
        return lerp(previous.door(), view.door());
    }

    public static double flaps() {
        return lerp(previous.flaps(), view.flaps());
    }

    public static double tilt() {
        return lerp(previous.tilt(), view.tilt());
    }

    public static double needle() {
        if (!view.dwelling() || !previous.dwelling()) return view.needle();
        return lerp(previous.needle(), view.needle());
    }

    public static double sinceSync() {
        return (System.nanoTime() - arrived) / 1e9;
    }

    private static double lerp(double a, double b) {
        if (Math.abs(b - a) > 30) return b;
        return a + (b - a) * blend();
    }

    public static void reset() {
        view = SynthView.EMPTY;
        previous = SynthView.EMPTY;
    }
}
