package dev.mirny.zarya.common;

public enum AuthAction {
    DELTA(AlertCode.DELTA), GAMMA(AlertCode.GAMMA), EPSILON(AlertCode.EPSILON), PROTECTION(null);

    public final AlertCode code;
    public final String label;

    AuthAction(AlertCode code) {
        this.code = code;
        this.label = code == null ? "PROTECTION" : "CODE " + name();
    }

    public static AuthAction at(int i) {
        return i >= 0 && i < values().length ? values()[i] : null;
    }
}
