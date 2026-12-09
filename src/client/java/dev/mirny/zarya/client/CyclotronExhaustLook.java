package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.CyclotronStates;
import dev.mirny.zarya.common.CyclotronView;

public record CyclotronExhaustLook(float smoke, float fire, float speed) {
    public static final CyclotronExhaustLook QUIET = new CyclotronExhaustLook(0, 0, 1);
    public static final float RUNNING_SMOKE = 0.12F;
    public static final float STRAY_SMOKE = 0.35F;
    public static final float FAULT_SMOKE = 5.5F;
    public static final float SMOULDER_SMOKE = 0.15F;
    public static final double FLAMES_FROM = 20;

    public static CyclotronExhaustLook of(CyclotronView v) {
        switch (v.state()) {
            case CyclotronStates.RUNNING -> {
                float stray = (float) Math.max(0, Math.min(1, v.stray()));
                return new CyclotronExhaustLook(stray > 0 ? STRAY_SMOKE + 0.5F * stray : RUNNING_SMOKE, 0, 1);
            }
            case CyclotronStates.FAULT -> {
                double k = Math.max(0, Math.min(1, v.fault() / CyclotronParts.BLAST_AT));
                float fire = v.fault() > FLAMES_FROM ? (float) ((v.fault() - FLAMES_FROM) / (CyclotronParts.BLAST_AT - FLAMES_FROM)) * 0.6F : 0;
                return new CyclotronExhaustLook(0.8F + FAULT_SMOKE * (float) (k * k), fire, 1 + (float) k);
            }
            case CyclotronStates.BROKEN -> {
                return new CyclotronExhaustLook(SMOULDER_SMOKE, 0, 0.6F);
            }
            default -> {
                return QUIET;
            }
        }
    }
}
