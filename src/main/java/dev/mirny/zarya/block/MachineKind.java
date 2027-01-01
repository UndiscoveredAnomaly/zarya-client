package dev.mirny.zarya.block;

public enum MachineKind {
    GENERATOR("generator", "Generator"),
    TRANSFORMER("transformer", "Transformer"),
    COMMS_SERVER("comms_server", "Comms Server"),
    PUMP_BEARING("pump_bearing", "Pump Bearing"),
    PUMP_TERMINAL_BOX("pump_terminal_box", "Pump Terminal Box"),
    PUMP_CASING("pump_casing", "Pump Casing"),
    COOLANT_PIPE("pipe_leaking", "Coolant Pipe"),
    COOLANT_PIPE_VERTICAL("pipe_leaking_vertical", "Coolant Pipe"),
    SELF_DESTRUCT("self_destruct", "Self-Destruct Device"),
    WALL_DEFIB("wall_defib", "Wall Defibrillator"),
    IV_STAND("iv_stand", "IV Stand"),
    FIRST_AID_CABINET("first_aid_cabinet", "First Aid Cabinet"),
    BLOOD_FRIDGE("blood_fridge", "Blood Fridge"),
    INSTRUMENT_TRAY("instrument_tray", "Instrument Tray"),
    HOT_PLATE("hot_plate", "Hot Plate"),
    CHEM_DISPENSER("chem_dispenser", "Chem Dispenser"),
    CHEM_MASTER("chem_master", "ChemMaster"),
    CRYO_SLEEPER("cryo_sleeper", "Cryo Sleeper"),
    STASIS_BED("stasis_bed", "Stasis Bed"),
    ANAESTHETIC_MACHINE("anaesthetic_machine", "Anaesthetic Machine"),
    MORGUE_DRAWER("morgue_drawer", "Morgue Drawer"),
    ORGAN_GROWER("organ_grower", "Organ Grower"),
    SINK("sink", "Sink"),
    WELDING_FUEL_TANK("welding_fuel_tank", "Welding Fuel Tank");

    private static final java.util.Set<MachineKind> MEDICAL = java.util.Set.of(WALL_DEFIB, IV_STAND, FIRST_AID_CABINET, BLOOD_FRIDGE, INSTRUMENT_TRAY, HOT_PLATE, CHEM_DISPENSER, CHEM_MASTER, CRYO_SLEEPER, STASIS_BED, ANAESTHETIC_MACHINE, MORGUE_DRAWER, ORGAN_GROWER, SINK, WELDING_FUEL_TANK);

    public final String model;
    public final String title;
    private MachineShape shape;

    MachineKind(String model, String title) {
        this.model = model;
        this.title = title;
    }

    public boolean holdsPeople() {
        return this == CRYO_SLEEPER || this == MORGUE_DRAWER;
    }

    public int slots() {
        return switch (this) {
            case HOT_PLATE -> 1;
            case CHEM_DISPENSER -> 26;
            case CHEM_MASTER -> 28;
            case IV_STAND -> 2;
            case INSTRUMENT_TRAY, MORGUE_DRAWER -> 9;
            case ORGAN_GROWER -> 27;
            case BLOOD_FRIDGE -> 18;
            case FIRST_AID_CABINET -> 27;
            default -> 0;
        };
    }

    public boolean medical() {
        return MEDICAL.contains(this);
    }

    public synchronized MachineShape shape() {
        if (shape == null) shape = MachineShape.load(model);
        return shape;
    }
}
