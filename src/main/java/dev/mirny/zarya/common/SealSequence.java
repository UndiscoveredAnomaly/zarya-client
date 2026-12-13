package dev.mirny.zarya.common;

import java.nio.ByteBuffer;
import java.util.Arrays;

public final class SealSequence {
    public static final int LOCKS = 4;
    public static final int AUTH_TICKS = 60 * 20;
    public static final int COUNTDOWN_TICKS = 60 * 20;
    public static final int FAULT_TICKS = 6 * 20;
    public static final int CHARGE_TICKS = 10 * 20;
    public static final int HYDRAULIC_DRAIN_TICKS = 30 * 20;

    public enum Phase { IDLE, COUNTDOWN, READY, ARMED, OPENED }

    private final boolean[] inputs = new boolean[2];
    private final boolean[] unlocked = new boolean[LOCKS];
    private boolean authorized;
    private boolean locked;
    private int authLeft;
    private Phase phase = Phase.IDLE;
    private int countdownLeft;
    private boolean doorWanted;
    private int faultLeft;
    private double hydraulic;
    private double charge;
    private double doorPosition;
    private boolean doorMoving;
    private boolean resetPending;

    public Phase phase() {
        return phase;
    }

    public boolean locked() {
        return locked;
    }

    public boolean authorized() {
        return authorized;
    }

    public boolean input(int index) {
        return inputs[index];
    }

    public boolean unlocked(int index) {
        return unlocked[index];
    }

    public boolean allUnlocked() {
        for (boolean u : unlocked) if (!u) return false;
        return true;
    }

    public boolean doorWanted() {
        return doorWanted;
    }

    public int countdownLeft() {
        return countdownLeft;
    }

    public int authLeft() {
        return authLeft;
    }

    public boolean faulted() {
        return faultLeft > 0;
    }

    public double hydraulic() {
        return hydraulic;
    }

    public double accumulator() {
        return charge * (1 - 0.85 * doorPosition);
    }

    public double doorPosition() {
        return doorPosition;
    }

    public double pressure() {
        return 0.8 - 0.7 * doorPosition;
    }

    public boolean alarm() {
        return phase == Phase.ARMED || (phase == Phase.OPENED && doorWanted && doorPosition < 1);
    }

    public boolean consumeReset() {
        boolean r = resetPending;
        resetPending = false;
        return r;
    }

    private String refuse(String message) {
        faultLeft = FAULT_TICKS;
        return message;
    }

    public void setInput(int index, boolean active) {
        inputs[index] = active;
        if (phase == Phase.IDLE && !authorized && inputs[0] && inputs[1]) {
            authorized = true;
            authLeft = AUTH_TICKS;
        }
    }

    public String pullArm(boolean up) {
        if (!up) {
            reset();
            return null;
        }
        if (phase != Phase.IDLE) return null;
        if (!authorized) return refuse("Not authorized. Both card readers must authorize first.");
        phase = Phase.COUNTDOWN;
        countdownLeft = COUNTDOWN_TICKS;
        return null;
    }

    public String confirm() {
        return switch (phase) {
            case IDLE -> refuse("Not armed.");
            case COUNTDOWN -> refuse("The countdown is not complete.");
            case READY -> {
                phase = Phase.ARMED;
                locked = true;
                yield null;
            }
            case ARMED, OPENED -> null;
        };
    }

    public String setLock(int index, boolean release) {
        if (release) {
            if (phase != Phase.ARMED) return refuse(phase == Phase.OPENED ? "The seal is already open." : "The seal is not armed.");
            unlocked[index] = true;
            return null;
        }
        if (phase == Phase.OPENED) return refuse("The seal door is open.");
        unlocked[index] = false;
        return null;
    }

    public String setOpen(boolean open) {
        if (open) {
            if (phase == Phase.OPENED) return null;
            if (phase != Phase.ARMED) return refuse("The seal is not armed.");
            if (!allUnlocked()) return refuse("All four locks must be released.");
            phase = Phase.OPENED;
            doorWanted = true;
            authorized = false;
            return null;
        }
        if (phase == Phase.OPENED) doorWanted = false;
        return null;
    }

    public void reset() {
        phase = Phase.IDLE;
        authorized = false;
        locked = false;
        authLeft = 0;
        countdownLeft = 0;
        doorWanted = false;
        Arrays.fill(unlocked, false);
        resetPending = true;
    }

    public void tick(double position, boolean moving) {
        doorPosition = position;
        doorMoving = moving;
        if (faultLeft > 0) faultLeft--;
        switch (phase) {
            case IDLE -> {
                if (authorized && !locked && --authLeft <= 0) authorized = false;
                hydraulic = Math.max(0, hydraulic - 1.0 / HYDRAULIC_DRAIN_TICKS);
                charge = Math.max(0, charge - 1.0 / CHARGE_TICKS);
            }
            case COUNTDOWN -> {
                if (--countdownLeft <= 0) {
                    countdownLeft = 0;
                    phase = Phase.READY;
                }
                hydraulic = 1.0 - countdownLeft / (double) COUNTDOWN_TICKS;
            }
            case READY -> hydraulic = 1.0;
            case ARMED -> {
                hydraulic = 1.0;
                charge = Math.min(1, charge + 1.0 / CHARGE_TICKS);
            }
            case OPENED -> {
                hydraulic = 1.0;
                charge = Math.min(1, charge + 1.0 / CHARGE_TICKS);
                if (!doorWanted && !moving && position <= 0) {
                    reset();
                }
            }
        }
    }

    public boolean lamp(String id) {
        return switch (id) {
            case "seal_card1_auth" -> inputs[0] || authorized;
            case "seal_card1_deny" -> !(inputs[0] || authorized);
            case "seal_card2_auth" -> inputs[1] || authorized;
            case "seal_card2_deny" -> !(inputs[1] || authorized);
            case "seal_lamp_armed", "seal_status_armed" -> phase != Phase.IDLE;
            case "seal_lamp_count" -> phase == Phase.COUNTDOWN;
            case "seal_lamp_zero" -> phase != Phase.IDLE && phase != Phase.COUNTDOWN;
            case "seal_status_safe" -> phase == Phase.IDLE;
            case "seal_status_confirmed", "seal_armed" -> phase == Phase.ARMED || phase == Phase.OPENED;
            case "seal_status_alarm" -> alarm();
            case "seal_authorized" -> authorized;
            case "seal_fault" -> faultLeft > 0;
            case "seal_ready" -> phase == Phase.READY;
            case "seal_door_locks" -> allUnlocked();
            case "seal_door_moving" -> doorMoving;
            case "seal_door_open" -> doorPosition >= 1;
            default -> id.startsWith("seal_cd_") ? countdownLamp(id) : lockLamp(id);
        };
    }

    private static final String[] DIGIT_SEGMENTS = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg"};

    private int displaySeconds() {
        return phase == Phase.COUNTDOWN ? (countdownLeft + 19) / 20 : 0;
    }

    private boolean countdownLamp(String id) {
        if (phase == Phase.IDLE) return false;
        String[] f = id.split("_");
        if (f.length != 4) return false;
        if (f[2].equals("colon")) return phase != Phase.COUNTDOWN || countdownLeft % 20 >= 10;
        int digit = f[2].charAt(0) - '0';
        int seconds = Math.min(displaySeconds(), 99 * 60 + 59);
        int value = switch (digit) {
            case 0 -> seconds / 600;
            case 1 -> seconds / 60 % 10;
            case 2 -> seconds % 60 / 10;
            default -> seconds % 10;
        };
        return DIGIT_SEGMENTS[value].contains(f[3]);
    }

    private boolean lockLamp(String id) {
        if (!id.startsWith("seal_lock_") && !id.startsWith("seal_bolt_")) return false;
        String[] f = id.split("_");
        if (f.length != 4) return false;
        int i = f[2].charAt(0) - '1';
        if (i < 0 || i >= LOCKS) return false;
        boolean green = f[3].equals("green");
        return green == unlocked[i];
    }

    public double dial(String id) {
        return switch (id) {
            case "seal_hyd_needle" -> hydraulic;
            case "seal_accum_needle" -> accumulator();
            case "seal_pressure_needle" -> pressure();
            case "seal_door_needle" -> doorPosition;
            default -> Double.NaN;
        };
    }

    public static boolean owns(String id) {
        return id.startsWith("seal_");
    }

    public byte[] toBytes() {
        ByteBuffer b = ByteBuffer.allocate(64);
        b.put((byte) (inputs[0] ? 1 : 0)).put((byte) (inputs[1] ? 1 : 0)).put((byte) (authorized ? 1 : 0));
        b.putInt(authLeft).put((byte) phase.ordinal()).putInt(countdownLeft).put((byte) (doorWanted ? 1 : 0));
        b.putDouble(hydraulic).putDouble(charge).putInt(faultLeft).putDouble(doorPosition).put((byte) (doorMoving ? 1 : 0));
        b.put((byte) (locked ? 1 : 0));
        for (boolean u : unlocked) b.put((byte) (u ? 1 : 0));
        return Arrays.copyOf(b.array(), b.position());
    }

    public void fromBytes(byte[] data) {
        if (data.length < 47) return;
        ByteBuffer b = ByteBuffer.wrap(data);
        inputs[0] = b.get() != 0;
        inputs[1] = b.get() != 0;
        authorized = b.get() != 0;
        authLeft = b.getInt();
        int p = b.get();
        phase = p >= 0 && p < Phase.values().length ? Phase.values()[p] : Phase.IDLE;
        countdownLeft = b.getInt();
        doorWanted = b.get() != 0;
        hydraulic = b.getDouble();
        charge = b.getDouble();
        faultLeft = b.getInt();
        doorPosition = b.getDouble();
        doorMoving = b.get() != 0;
        locked = b.get() != 0;
        for (int i = 0; i < LOCKS; i++) unlocked[i] = b.get() != 0;
    }
}
