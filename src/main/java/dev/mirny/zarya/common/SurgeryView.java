package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public record SurgeryView(Stage stage, String name, String state, int brute, int burn, int toxin, int oxygen, int blood,
                          String procedure, String part, List<Row> steps, String tool, String item, boolean failed) {
    public enum Stage {
        NO_PATIENT, NOT_DRAPED, DRAPED, OFF
    }

    public record Row(String label, boolean done) {
    }

    public static final SurgeryView EMPTY = new SurgeryView(Stage.NO_PATIENT, "", "", 0, 0, 0, 0, 0, "", "", List.of(), "", "", false);
    public static final SurgeryView OFF = new SurgeryView(Stage.OFF, "", "", 0, 0, 0, 0, 0, "", "", List.of(), "", "", false);

    public int done() {
        for (int i = 0; i < steps.size(); i++) if (!steps.get(i).done()) return i;
        return steps.size();
    }

    public boolean complete() {
        return !steps.isEmpty() && done() == steps.size();
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("stage", stage.ordinal());
        tag.putString("name", name);
        tag.putString("state", state);
        tag.putIntArray("vitals", new int[]{brute, burn, toxin, oxygen, blood});
        tag.putString("procedure", procedure);
        tag.putString("part", part);
        ListTag rows = new ListTag();
        for (Row row : steps) {
            CompoundTag one = new CompoundTag();
            one.putString("label", row.label());
            one.putBoolean("done", row.done());
            rows.add(one);
        }
        tag.put("steps", rows);
        tag.putString("tool", tool);
        tag.putString("item", item);
        tag.putBoolean("failed", failed);
        return tag;
    }

    public static SurgeryView load(CompoundTag tag) {
        int[] vitals = tag.getIntArray("vitals");
        if (vitals.length < 5) return EMPTY;
        List<Row> rows = new ArrayList<>();
        ListTag list = tag.getList("steps", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) rows.add(new Row(list.getCompound(i).getString("label"), list.getCompound(i).getBoolean("done")));
        Stage stage = Stage.values()[Math.max(0, Math.min(Stage.values().length - 1, tag.getInt("stage")))];
        return new SurgeryView(stage, tag.getString("name"), tag.getString("state"), vitals[0], vitals[1], vitals[2], vitals[3], vitals[4],
                tag.getString("procedure"), tag.getString("part"), List.copyOf(rows), tag.getString("tool"), tag.getString("item"),
                tag.getBoolean("failed"));
    }
}
