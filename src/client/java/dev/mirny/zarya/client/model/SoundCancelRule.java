package dev.mirny.zarya.client.model;

public final class SoundCancelRule {
    public static final double REACH = 1.5;

    private SoundCancelRule() {
    }

    public static boolean allows(String category, String soundId, double ownerDistanceSqr, double otherDistanceSqr) {
        if (!"PLAYERS".equals(category)) return false;
        if (!soundId.startsWith("minecraft:") && !soundId.endsWith(".step")) return false;
        return ownerDistanceSqr <= REACH * REACH && otherDistanceSqr > REACH * REACH;
    }
}
