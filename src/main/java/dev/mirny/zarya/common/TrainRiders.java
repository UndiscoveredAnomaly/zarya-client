package dev.mirny.zarya.common;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TrainRiders {
    public static final int BOARD_TICKS = 10;
    public static final int GRACE_TICKS = 100;
    public static final int CONTACT_GAP_TICKS = 3;

    private static final TrainRiders CLIENT = new TrainRiders();
    private static final TrainRiders SERVER = new TrainRiders();

    private record Ride(UUID train, int since, int last, boolean boarded) {
    }

    private final Map<UUID, Ride> rides = new ConcurrentHashMap<>();

    public static TrainRiders of(boolean clientSide) {
        return clientSide ? CLIENT : SERVER;
    }

    public void standing(UUID rider, UUID train, int tick) {
        rides.compute(rider, (id, old) -> {
            boolean same = old != null && old.train.equals(train)
                    && within(old.last, tick, old.boarded ? GRACE_TICKS : CONTACT_GAP_TICKS);
            int since = same ? old.since : tick;
            boolean boarded = same && old.boarded || tick - since >= BOARD_TICKS;
            return new Ride(train, since, tick, boarded);
        });
    }

    public void leftSeat(UUID rider, UUID train, int tick) {
        rides.put(rider, new Ride(train, tick, tick, true));
    }

    public boolean spared(UUID rider, UUID train, int tick) {
        Ride ride = rides.get(rider);
        return ride != null && ride.boarded && ride.train.equals(train) && within(ride.last, tick, GRACE_TICKS);
    }

    private static boolean within(int from, int to, int limit) {
        int passed = to - from;
        return passed >= 0 && passed <= limit;
    }
}
