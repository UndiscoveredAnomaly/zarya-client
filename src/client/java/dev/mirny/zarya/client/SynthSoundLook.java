package dev.mirny.zarya.client;

import dev.mirny.zarya.common.SynthView;

public final class SynthSoundLook {
    public static final int BUZZ = 0;
    public static final int QPU_1 = 1;
    public static final int QPU_2 = 2;
    public static final int GAS = 3;
    public static final int LAYERS = 4;

    static final float COOLING = 0.35F;
    static final float GAS_BEFORE_VENT = 0.35F;
    static final double INTRO_RAMP = 3.0;
    static final double OUTRO_RAMP = 3.5;
    static final float[] GAIN = {0.7F, 1.0F, 1.0F, 1.0F};

    private SynthSoundLook() {
    }

    public static float[] levels(SynthView v) {
        float[] out = new float[LAYERS];
        if (!v.powered()) return out;
        switch (v.stage()) {
            case SynthView.INTRO -> out[BUZZ] = (float) Math.min(1, v.stageTime() / INTRO_RAMP);
            case SynthView.SYNTH -> {
                out[BUZZ] = 1;
                out[QPU_1] = v.overheat() ? COOLING : 1;
            }
            case SynthView.LATTICE -> {
                out[BUZZ] = 1;
                out[QPU_2] = 1;
            }
            case SynthView.ANNEAL -> out[GAS] = v.vented() ? 1 : GAS_BEFORE_VENT;
            case SynthView.OUTRO -> out[GAS] = (float) Math.max(0, 1 - v.stageTime() / OUTRO_RAMP);
            default -> {
            }
        }
        return out;
    }
}
