package dev.mirny.zarya.access;

public final class CharacterRoster {
    public static final int SLOTS = 20;

    private final CharacterSlot[] slots = new CharacterSlot[SLOTS];
    private int active = -1;

    public int active() {
        return active;
    }

    public CharacterSlot slot(int index) {
        return index >= 0 && index < SLOTS ? slots[index] : null;
    }

    public CharacterSlot activeSlot() {
        return slot(active);
    }

    public CharacterSlot put(int index) {
        if (index < 0 || index >= SLOTS) return null;
        if (slots[index] == null) slots[index] = new CharacterSlot();
        return slots[index];
    }

    public int count() {
        int n = 0;
        for (CharacterSlot s : slots) if (s != null) n++;
        return n;
    }

    public boolean select(int index) {
        if (index < 0 || index >= SLOTS) return false;
        put(index);
        active = index;
        return true;
    }

    public void restoreActive(int index) {
        active = index >= 0 && index < SLOTS && slots[index] != null ? index : -1;
    }

    public boolean delete(int index) {
        if (slot(index) == null) return false;
        slots[index] = null;
        if (active == index) {
            active = -1;
            for (int i = 0; i < SLOTS; i++) {
                if (slots[i] != null) {
                    active = i;
                    break;
                }
            }
        }
        return true;
    }
}
