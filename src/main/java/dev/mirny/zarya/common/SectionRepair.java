package dev.mirny.zarya.common;

public enum SectionRepair {
    UNBOLT(ToolUse.WRENCH, 4F, "Removing the bolts", "Bolts removed."),
    REMOVE(ToolUse.LEVER, 3F, "Prying out the old section", "Old section removed."),
    FIT(null, 3F, "Fitting the new section", "New section fitted."),
    WELD(ToolUse.WELD, 5F, "Welding the new section", "Section welded.");

    public final ToolUse tool;
    public final float seconds;
    public final String doing;
    public final String finished;

    SectionRepair(ToolUse tool, float seconds, String doing, String finished) {
        this.tool = tool;
        this.seconds = seconds;
        this.doing = doing;
        this.finished = finished;
    }

    public static SectionRepair at(int step) {
        SectionRepair[] all = values();
        return all[Math.max(0, Math.min(all.length - 1, step))];
    }
}
