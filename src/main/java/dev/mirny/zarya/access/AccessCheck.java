package dev.mirny.zarya.access;

import java.util.Set;

public final class AccessCheck {
    private AccessCheck() {
    }

    public static boolean passes(Set<AccessFlag> required, boolean requireAll, Set<AccessFlag> held) {
        if (required.isEmpty()) return true;
        if (requireAll) return held.containsAll(required);
        for (AccessFlag flag : required) if (held.contains(flag)) return true;
        return false;
    }
}
