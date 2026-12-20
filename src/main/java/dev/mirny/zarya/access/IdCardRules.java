package dev.mirny.zarya.access;

import java.util.EnumSet;
import java.util.Set;

public final class IdCardRules {
    public static final int MIN_AGE = 17;
    public static final int MAX_AGE = 85;
    public static final int NAME_LIMIT = 32;

    private IdCardRules() {
    }

    public static boolean canAuthorise(Set<AccessFlag> authorizer) {
        return authorizer.contains(AccessFlag.XO);
    }

    public static Set<AccessFlag> extras(Set<AccessFlag> card, Set<AccessFlag> trim) {
        Set<AccessFlag> out = EnumSet.noneOf(AccessFlag.class);
        out.addAll(card);
        out.removeAll(trim);
        return out;
    }

    public static boolean flagAllowed(IdTier tier, AccessFlag flag) {
        return flag != AccessFlag.DIRECTOR || tier == IdTier.GOLD;
    }

    public static boolean roomFor(IdTier tier, Set<AccessFlag> card, Set<AccessFlag> trim) {
        return tier.unlimited() || extras(card, trim).size() < tier.extrasCap();
    }

    public static boolean canAdd(IdTier tier, Set<AccessFlag> card, Set<AccessFlag> trim, AccessFlag flag) {
        return !trim.contains(flag) && !card.contains(flag) && flagAllowed(tier, flag) && roomFor(tier, card, trim);
    }

    public static boolean consoleRefuses(IdTier tier) {
        return tier == IdTier.CENTCOM;
    }

    public static boolean canTrim(IdTier card, IdTier trim) {
        return trim.ordinal() <= card.ordinal();
    }

    public static Set<AccessFlag> afterTrimChange(Set<AccessFlag> card, Set<AccessFlag> oldTrim, Set<AccessFlag> newTrim) {
        Set<AccessFlag> out = extras(card, oldTrim);
        out.addAll(newTrim);
        return out;
    }

    public static Set<AccessFlag> applyTemplate(IdTier tier, Set<AccessFlag> card, Set<AccessFlag> trim, Set<AccessFlag> template) {
        Set<AccessFlag> out = EnumSet.noneOf(AccessFlag.class);
        out.addAll(card);
        out.addAll(trim);
        for (AccessFlag flag : template) {
            if (out.contains(flag)) continue;
            if (canAdd(tier, out, trim, flag)) out.add(flag);
        }
        return out;
    }

    public static int clampAge(int age) {
        return Math.max(MIN_AGE, Math.min(MAX_AGE, age));
    }
}
