package dev.mirny.zarya.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class MaintenancePlaylist {
    public static final int MIN_GAP_TICKS = 100;
    public static final int MAX_GAP_TICKS = 200;

    public static final List<String> TRACKS = List.of(
            "ambimaint", "ambimaint1", "ambimaint2", "ambimaint3", "ambimaint4", "ambimaint5", "ambimaint6",
            "ambimaint7", "ambimaint8", "ambimaint9", "ambimaint10", "ambimaint11", "ambimaint12",
            "maintambience", "source_corridor2", "lowhiss1", "lowhiss2", "lowhiss3", "lowhiss4");

    private final Random random;
    private final List<String> remaining = new ArrayList<>();
    private String last;

    public MaintenancePlaylist(Random random) {
        this.random = random;
    }

    public String next() {
        if (remaining.isEmpty()) {
            remaining.addAll(TRACKS);
            Collections.shuffle(remaining, random);
            if (remaining.get(0).equals(last)) Collections.swap(remaining, 0, remaining.size() - 1);
        }
        last = remaining.remove(0);
        return last;
    }

    public int gapTicks() {
        return MIN_GAP_TICKS + random.nextInt(MAX_GAP_TICKS - MIN_GAP_TICKS + 1);
    }
}
