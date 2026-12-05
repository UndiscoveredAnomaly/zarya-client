package dev.mirny.zarya.common;

public enum FanState {
    OFF("OFF"), STARTING("STARTING"), ON("ON"), SLOWING("SLOWING");

    public final String display;

    FanState(String display) {
        this.display = display;
    }
}
