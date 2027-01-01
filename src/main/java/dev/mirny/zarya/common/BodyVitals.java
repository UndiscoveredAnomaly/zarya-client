package dev.mirny.zarya.common;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record BodyVitals(UUID owner, String state, boolean unconscious, boolean lying, boolean heartStopped, boolean irradiated, float health, float blood, float bleeding,
                         float dose, List<Float> totals, List<Float> brute, List<Float> burn, List<Float> organs, List<Wound> wounds) {
    public static final List<String> KINDS = List.of("brute", "burn", "toxin", "oxygen", "stamina");
    public static final List<String> PARTS = List.of("head", "chest", "left_arm", "right_arm", "left_leg", "right_leg");
    public static final List<String> ORGANS = List.of("brain", "heart", "lungs", "liver", "stomach");
    public static final float MAX_HEALTH = 100;
    public static final String STABLE = "stable";
    public static final String DEAD = "dead";

    public record Wound(String part, String type, int level) {
    }

    public static BodyVitals healthy(UUID owner) {
        return new BodyVitals(owner, STABLE, false, false, false, false, MAX_HEALTH, 1, 0, 0, zeros(KINDS), zeros(PARTS), zeros(PARTS), zeros(ORGANS), List.of());
    }

    private static List<Float> zeros(List<String> names) {
        return Collections.nCopies(names.size(), 0F);
    }
}
