package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CrewRow;
import java.util.List;

public final class CrewState {
    private static List<CrewRow> crew = List.of();
    private static List<CrewRow> tracked = List.of();
    private static int self;

    private CrewState() {
    }

    static void receive(boolean portable, int own, List<CrewRow> rows) {
        if (portable) {
            tracked = rows;
            self = own;
        } else {
            crew = rows;
        }
    }

    public static List<CrewRow> crew() {
        return crew;
    }

    public static List<CrewRow> tracked() {
        return tracked;
    }

    public static int self() {
        return self;
    }

    static void clear() {
        crew = List.of();
        tracked = List.of();
        self = 0;
        CrewHearts.clear();
    }
}
