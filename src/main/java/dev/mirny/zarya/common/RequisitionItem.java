package dev.mirny.zarya.common;

public enum RequisitionItem {
    QCC("Quantum Computing Chip", "QCC", 3, 1000),
    EMPTY_FUEL_CELLS("Empty Fuel Cell", "EMPTY CELL", 6, 800),
    STABLE_FUEL_CELLS("Stable Fuel Cell", "STABLE CELL", 3, 3600),
    DIESEL("Diesel Can", "DIESEL", 4, 600),
    BLANK_ID_CARDS("Blank ID Card", "BLANK ID", 5, 1500),
    CAPACITORS("Capacitor", "CAPACITOR", 4, 1200),
    FUEL_LINE_SECTIONS("Fuel Line Section", "FUEL LINE", 2, 600),
    TRANSFORMER_PART("Transformer Part", "XFMR PART", 1, 750),
    CYCLOTRON_REPAIR_KIT("Cyclotron Repair Kit", "CYC REPAIR KIT", 1, 2000),
    AIR_FILTERS("Generator Air Filter", "AIR FILTER", 2, 400),
    OIL_FILTERS("Generator Oil Filter", "OIL FILTER", 4, 400),
    STARTER_MOTORS("Starter Motor", "STARTER", 1, 900),
    TURBOCHARGERS("Turbocharger", "TURBO", 1, 1400),
    FUSES("Comms Server Fuse", "FUSE", 4, 400),
    CABLE_COILS("Cable Coil", "CABLE", 8, 400),
    READER_BOARDS("Reader Board", "RDR BOARD", 2, 400),
    CHEM_P("Chemical Canister (P)", "CHEM P", 9, 450),
    CHEM_S("Chemical Canister (S)", "CHEM S", 8, 400),
    CHEM_D("Chemical Canister (D)", "CHEM D", 8, 400),
    CHEM_SUPPLIES("Chemistry Supplies", "CHEM SUPPLIES", 1, 350),
    MEDICAL_SUPPLIES("Medical Supplies", "MED SUPPLIES", 1, 450);

    public final String name;
    public final String shortName;
    public final int count;
    public final int price;

    RequisitionItem(String name, String shortName, int count, int price) {
        this.name = name;
        this.shortName = shortName;
        this.count = count;
        this.price = price;
    }

    public String consoleLabel() {
        return shortName + " X" + count;
    }

    public String crateLabel() {
        return name.toUpperCase(java.util.Locale.ROOT) + " X" + count;
    }

    public static RequisitionItem at(int index) {
        RequisitionItem[] all = values();
        return index >= 0 && index < all.length ? all[index] : null;
    }
}
