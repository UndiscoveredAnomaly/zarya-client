package dev.mirny.zarya.common;

import java.util.List;

public enum RepairKind {
    PUMP_BEARING("bearing", Cover.TOOL, ToolUse.WRENCH, 6, true, false, "Seized bearing. Free it with a wrench.",
            List.of(Step.tool(ToolUse.WRENCH, 4F, "Freeing the bearing", "Free the bearing with a wrench."))),
    PUMP_TERMINAL("motor wiring", Cover.TOOL, ToolUse.SCREW, 4, true, false,
            "Burnt motor wiring. Cut it out with wirecutters, then splice in cable.",
            List.of(Step.tool(ToolUse.CUT, 2F, "Cutting out the burnt wires", "Cut out the burnt wires."),
                    Step.tool(ToolUse.SPLICE, 3F, "Splicing in new cable", "Splice in new cable."))),
    PUMP_CASING("pump casing", Cover.NONE, null, 0, false, false, "Cracked casing. Weld it.",
            List.of(Step.tool(ToolUse.WELD, 5F, "Welding the casing", "Weld the crack."))),
    PIPE_LEAK("coolant pipe", Cover.NONE, null, 0, false, false, "Split pipe. Weld it.",
            List.of(Step.tool(ToolUse.WELD, 5F, "Welding the pipe", "Weld the split."))),
    GEN_AIR_FILTER("air filter", Cover.TOOL, ToolUse.WRENCH, 4, true, true, "Clogged air filter. Replace it.",
            List.of(Step.part(RepairPart.AIR_FILTER, 3F, "Fitting the air filter", "Fit a new air filter."))),
    GEN_OIL_FILTER("oil filters", Cover.HAND, null, 0, true, true, "Blocked oil filter. Replace it.",
            List.of(Step.part(RepairPart.OIL_FILTER, 3F, "Screwing on the oil filter", "Screw on a new oil filter."))),
    GEN_STARTER("starter motor", Cover.TOOL, ToolUse.WRENCH, 2, true, true, "Burnt out starter motor. Replace it.",
            List.of(Step.part(RepairPart.STARTER_MOTOR, 4F, "Fitting the starter motor", "Fit a new starter motor."))),
    GEN_TURBO("turbocharger", Cover.TOOL, ToolUse.WRENCH, 4, true, true, "Seized turbocharger. Replace it.",
            List.of(Step.part(RepairPart.TURBOCHARGER, 4F, "Fitting the turbocharger", "Fit a new turbocharger."))),
    TRANSFORMER("control cabinet", Cover.HAND, null, 0, true, false,
            "Burnt contact module and wiring. Cut out the wiring, swap the module, splice in cable.",
            List.of(Step.tool(ToolUse.CUT, 3F, "Cutting out the burnt wiring", "Cut out the burnt wiring."),
                    Step.pull("Prying out the contact module", "Pry out the burnt contact module with a crowbar."),
                    Step.insert(RepairPart.CONTACT_MODULE, "Sliding in the contact module", "Slide in a new transformer part."),
                    Step.tool(ToolUse.SPLICE, 4F, "Splicing in new cable", "Splice in new cable."))),
    COMMS_FUSE("fuses", Cover.TOOL, ToolUse.SCREW, 4, true, false, "Blown fuse. Replace it.",
            List.of(Step.part(RepairPart.FUSE, 2F, "Replacing the fuse", "Put in a new fuse.")));

    public static final float FASTENER_SECONDS = 0.6F;
    public static final float DIAGNOSE_SECONDS = 1.5F;

    public enum Cover {
        NONE,
        HAND,
        TOOL
    }

    public record Step(ToolUse tool, RepairPart part, float seconds, String doing, String instruction, boolean slides) {
        static Step tool(ToolUse tool, float seconds, String doing, String instruction) {
            return new Step(tool, null, seconds, doing, instruction, false);
        }

        static Step part(RepairPart part, float seconds, String doing, String instruction) {
            return new Step(null, part, seconds, doing, instruction, false);
        }

        static Step pull(String doing, String instruction) {
            return new Step(ToolUse.LEVER, null, 0, doing, instruction, true);
        }

        static Step insert(RepairPart part, String doing, String instruction) {
            return new Step(null, part, 0, doing, instruction, true);
        }
    }

    public final String label;
    public final Cover cover;
    public final ToolUse coverTool;
    public final int fasteners;
    public final boolean hidden;
    public final boolean openOnlyWhenFaulty;
    public final String diagnosis;
    public final List<Step> steps;

    RepairKind(String label, Cover cover, ToolUse coverTool, int fasteners, boolean hidden, boolean openOnlyWhenFaulty,
               String diagnosis, List<Step> steps) {
        this.label = label;
        this.cover = cover;
        this.coverTool = coverTool;
        this.fasteners = fasteners;
        this.hidden = hidden;
        this.openOnlyWhenFaulty = openOnlyWhenFaulty;
        this.diagnosis = diagnosis;
        this.steps = steps;
    }
}
